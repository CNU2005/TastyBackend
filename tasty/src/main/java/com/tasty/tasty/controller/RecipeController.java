package com.tasty.tasty.controller;

import com.tasty.tasty.model.Recipe;
import com.tasty.tasty.repository.RecipeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.bson.types.ObjectId;

import java.util.List;
import java.util.ArrayList;

@RestController
@CrossOrigin
@RequestMapping("/recipes")
public class RecipeController {

    @Autowired
    RecipeRepository recipeRepository;

    // 👉 GET ALL RECIPES
    @GetMapping
    public List<Recipe> getAllRecipes(){
        return recipeRepository.findAll();
    }

    // 👉 GET SINGLE RECIPE
    @GetMapping("/{id}")
    public Recipe getRecipeById(@PathVariable String id){

        if(!ObjectId.isValid(id)) return null;

        ObjectId objId = new ObjectId(id);

        return recipeRepository.findById(objId).orElse(null);
    }

    // 👉 QUANTITY
    @GetMapping("/{id}/quantity")
    public Recipe calculateQuantity(
            @PathVariable String id,
            @RequestParam int members){

        if(!ObjectId.isValid(id)) return null;

        ObjectId objId = new ObjectId(id);

        Recipe recipe = recipeRepository.findById(objId).orElse(null);

        if(recipe == null) return null;

        recipe.getIngredients().forEach(i -> {
            i.setQuantity(i.getQuantity() * members);
        });

        return recipe;
    }

    // 👉 SEARCH
    @GetMapping("/search")
    public List<Recipe> searchRecipe(@RequestParam String name){

        List<Recipe> recipes = recipeRepository.searchByTitle(name);

        return recipes.stream().limit(20).toList();
    }

    // 👉 RECOMMEND
    @PostMapping("/recommend")
    public List<Recipe> recommendRecipes(@RequestBody List<String> ingredients){

        List<Recipe> result = new ArrayList<>();

        for(String ing : ingredients){
            result.addAll(recipeRepository.recommendRecipes(ing));
        }

        return result.stream().distinct().limit(20).toList();
    }

    // 👉 TIME FILTER
    @GetMapping("/filter/time")
public List<Recipe> filterByTime(@RequestParam int minutes){
    return recipeRepository.findByCookingTimeLessThanEqual(minutes);
}

    // 👉 BUDGET FILTER
    @GetMapping("/filter/budget")
    public List<Recipe> filterByBudget(@RequestParam int amount){

        List<Recipe> allRecipes = recipeRepository.findAll();

        List<Recipe> result = new ArrayList<>();

        for(Recipe r : allRecipes){

            int totalCost = r.getIngredients()
                             .stream()
                             .mapToInt(i -> i.getPrice())
                             .sum();

            if(totalCost <= amount){
                result.add(r);
            }
        }

        return result.stream().limit(20).toList();
    }

}