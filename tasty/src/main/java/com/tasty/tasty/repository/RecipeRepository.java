package com.tasty.tasty.repository;

import com.tasty.tasty.model.Recipe;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

import org.bson.types.ObjectId;
import org.springframework.data.mongodb.repository.Query;




public interface RecipeRepository extends MongoRepository<Recipe,ObjectId>{
@Query("{ 'ingredients.name': { $regex: ?0, $options: 'i' } }")
List<Recipe> recommendRecipes(String ingredient);
@Query("{ 'title': { $regex: ?0, $options: 'i' } }")
List<Recipe> searchByTitle(String name);
List<Recipe> findByCookingTimeLessThanEqual(int time);
List<Recipe> findByTypeIgnoreCase(String type);
}