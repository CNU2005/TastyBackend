package com.tasty.tasty.controller;

import com.tasty.tasty.model.MealSchedule;
import com.tasty.tasty.model.Recipe;
import com.tasty.tasty.model.User;
import com.tasty.tasty.repository.UserRepository;
import com.tasty.tasty.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import com.tasty.tasty.repository.MealScheduleRepository;
import com.tasty.tasty.repository.RecipeRepository;
@RestController
@CrossOrigin
@RequestMapping("/users")
public class UserController {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final RecipeRepository recipeRepository;
    private final MealScheduleRepository mealScheduleRepository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // ✅ Constructor Injection (SAFE METHOD)
    public UserController(UserRepository userRepository,
                      JwtUtil jwtUtil,
                      RecipeRepository recipeRepository,
                      MealScheduleRepository mealScheduleRepository){

    this.userRepository = userRepository;
    this.jwtUtil = jwtUtil;
    this.recipeRepository = recipeRepository;
    this.mealScheduleRepository = mealScheduleRepository;
}
    // 👉 SIGNUP API
    @PostMapping("/signup")
    public String signup(@RequestBody User user){

        User existingUser = userRepository
        .findByEmail(user.getEmail())
        .orElse(null);

        if(existingUser != null){
            return "Email already exists";
        }

        String hashedPassword = encoder.encode(user.getPassword());
        user.setPassword(hashedPassword);

        userRepository.save(user);

        return "Signup Successful";
    }

    // 👉 LOGIN API
    @PostMapping("/login")
    public String login(@RequestBody User user){

        User existingUser = userRepository
        .findByEmail(user.getEmail())
        .orElse(null);
        if(existingUser == null){
            return "User Not Found";
        }

        if(!encoder.matches(user.getPassword(), existingUser.getPassword())){
            return "Invalid Password";
        }

        // ✅ JWT Token Generate
        String token = jwtUtil.generateToken(existingUser.getId().toString());

        return token;
    }
  @PostMapping("/favorite/{recipeId}")
public ResponseEntity<?> addFavorite(
        @PathVariable String recipeId,
        HttpServletRequest request
){

    String userId = request.getAttribute("userId").toString();

    User user = userRepository
        .findById(new ObjectId(userId))
        .orElseThrow();

    // ⭐ IMPORTANT FIX ⭐
    if(user.getFavorites() == null){
        user.setFavorites(new ArrayList<>());
    }

    user.getFavorites().add(new ObjectId(recipeId));

    userRepository.save(user);
    return ResponseEntity.ok("Added to favorites");
}
@GetMapping("/favorites")
public List<Recipe> getFavorites(HttpServletRequest request){

    String userId = (String) request.getAttribute("userId");

    if(userId == null){
        throw new RuntimeException("User not authenticated");
    }

    ObjectId uid = new ObjectId(userId);

    User user = userRepository.findById(uid).orElse(null);

    if(user == null || user.getFavorites() == null){
        return new ArrayList<>();
    }

    List<ObjectId> recipeIds = user.getFavorites();

    return recipeRepository.findAllById(recipeIds);
}
@PostMapping("/schedule")
public String setSchedule(@RequestBody MealSchedule schedule,
                          HttpServletRequest request){

    String userId = (String) request.getAttribute("userId");

    schedule.setUserId(new ObjectId(userId));

    mealScheduleRepository.save(schedule);

    return "Schedule Saved";
}
@GetMapping("/feed")
public List<Recipe> personalizedFeed(HttpServletRequest request){

    String userId = (String) request.getAttribute("userId");

    ObjectId uid = new ObjectId(userId);

    String today =
            java.time.LocalDate.now()
            .getDayOfWeek()
            .toString();

    today = today.substring(0,1)
            + today.substring(1).toLowerCase();

    MealSchedule schedule =
            mealScheduleRepository
            .findByUserIdAndDay(uid,today);

    if(schedule == null) return new ArrayList<>();

    String pref = schedule.getPreference();

    return recipeRepository
        .findByTypeIgnoreCase(pref)
        .stream()
        .limit(20)
        .toList();
}
}