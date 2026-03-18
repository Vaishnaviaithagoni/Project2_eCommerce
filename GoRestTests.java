package RestAPI;

import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.response.Response;

import java.util.Random;

import org.json.JSONObject;
import org.testng.Assert;
import org.testng.annotations.BeforeTest;

public class GoRestTests {
	String baseURL = "https://gorest.co.in/public/v2";

		
    String token = "Bearer 86207ea13fb757d627802cd3c025a71f93339690be8d7402bceda41cc7b37665";

    int userId;      // store created user id
    int postId;      // store created post id

    // --------------------------------------------
    @BeforeTest
    public void setup() {
        RestAssured.baseURI = baseURL;
    }

    // --------------------------------------------
    @Test(priority = 1)
    public void getUsers() {

        Response res = RestAssured
                .given()
                .header("Authorization", token)
                .header("Content-Type","application/json")
                .header("Accept","application/json")
                .when()
                .get("https://gorest.co.in/public/v2/users");
               // .then()
                //.extract().response();
        res.then().log().body();

        Assert.assertEquals(res.statusCode(), 200);
        //Assert.assertTrue(res.jsonPath().getList("$").size() > 0);
    }

    // --------------------------------------------
    @Test(priority = 2)
    public void createUser() {

        String email = "vaishnavi" + new Random().nextInt(10000) + "@gmail.com";

        JSONObject body = new JSONObject();
        body.put("name", "John");
        body.put("gender", "male");
        body.put("email", email);
        body.put("status", "active");

        Response res = RestAssured
                .given()
                .header("Authorization", token)
                .header("Content-Type","application/json")
                .header("Accept","application/json")
                .body(body.toString())
                .when()
                .post("https://gorest.co.in/public/v2/users")
                .then()
                .extract().response();

        Assert.assertEquals(res.statusCode(), 201);

        userId = res.jsonPath().getInt("id");
        System.out.println("Created User ID: " + userId);
    }

    // --------------------------------------------
    @Test(priority = 3)
    public void updateUser() {

        JSONObject updated = new JSONObject();
        updated.put("name", "Tom");
        updated.put("gender", "male");
        updated.put("email", "tom" + new Random().nextInt(9999) + "@gmail.com");
        updated.put("status", "active");

        Response res = RestAssured
                .given()
                .header("Authorization", token)
                .header("Content-Type","application/json")
                .header("Accept","application/json")
                .body(updated.toString())
                .when()
                .put("/users/" + userId)


                .then()
                .extract().response();

        Assert.assertEquals(res.statusCode(), 200);
        Assert.assertTrue(res.asString().contains("Tom"));
    }


    // ---------------- POSTS API ----------------------

    @Test(priority = 4)
    public void getPosts() {

        Response res = RestAssured
                .given()
                .header("Authorization", token)
                .header("Content-Type","application/json")
                .header("Accept","application/json")
                
                .when()
                .get("https://gorest.co.in/public/v2/posts")
                .then()
                .extract().response();

        Assert.assertEquals(res.statusCode(), 200);

        int uid = res.jsonPath().getInt("[0].user_id");
        System.out.println("Sample user_id from Posts = " + uid);
    }

    // -----------------------------------------------------
    @Test(priority = 5)
   
    public void createPost() {

        JSONObject body = new JSONObject();
        body.put("user_id", userId);
        body.put("title", "My First Post");
        body.put("body", "This is a test post");

        Response res = RestAssured
                .given()
                .header("Authorization", token)
                .header("Content-Type","application/json")
                .header("Accept","application/json")
                .body(body.toString())
                .when()
                .post("https://gorest.co.in/public/v2/posts")
                .then()
                .extract().response();

        System.out.println("Response Body: " + res.asPrettyString());   // ADD THIS

        Assert.assertEquals(res.statusCode(), 201);

        postId = res.jsonPath().getInt("id");
        System.out.println("Created Post ID: " + postId);
    }


    // -----------------------------------------------------
    @Test(priority = 6)
    public void updatePost() {

        JSONObject body = new JSONObject();
        body.put("user_id", userId);
        body.put("title", "My Updated Post");
        body.put("body", "This is an updated post text");

        Response res = RestAssured
                .given()
                .header("Authorization", token)
                .header("Content-Type","application/json")
                .header("Accept","application/json")
                .body(body.toString())
                .when()
                .put("/posts/" + postId)
                .then()
                .extract().response();

        Assert.assertEquals(res.statusCode(), 200);
        Assert.assertTrue(res.asString().contains("My Updated Post"));
    }

    // -----------------------------------------------------
    @Test(priority = 7)
    public void deletePost() {

        Response res = RestAssured
                .given()
                .header("Authorization", token)
                .header("Content-Type","application/json")
                .header("Accept","application/json")
                .when()
                .delete("/posts/" + postId)
                .then()
                .extract().response();

        Assert.assertEquals(res.statusCode(), 204);
    }
    @Test(priority = 8)
    public void deleteUser() {

        Response res = RestAssured
                .given()
                .header("Authorization", token)
                .header("Content-Type","application/json")
                .header("Accept","application/json")
                
                .when()
                .delete("/users/" + userId)
                .then()
                .extract().response();

        Assert.assertEquals(res.statusCode(), 204);
    }
}