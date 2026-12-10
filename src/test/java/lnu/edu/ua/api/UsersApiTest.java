package lnu.edu.ua.api;

import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Step;
import io.qameta.allure.Story;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

@Epic("AI-Native QA Framework")
@Feature("REST API-автотести Users")
public class UsersApiTest {
    private static final Logger LOGGER = LoggerFactory.getLogger(UsersApiTest.class);

    @BeforeAll
    public static void setupBaseUri() {
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    @Step("Надсилання GET-запиту на /users/{userId}")
    private Response getUserById(int userId) {
        LOGGER.info("Sending GET /users/{}", userId);
        return given()
                .when()
                .get("/users/{id}", userId);
    }

    @Step("Надсилання POST-запиту на /users для створення користувача «{name}»")
    private Response createUser(String name, String email) {
        LOGGER.info("Sending POST /users for name={}", name);
        return given()
                .contentType(ContentType.JSON)
                .body(Map.of("name", name, "email", email))
                .when()
                .post("/users");
    }

    @ParameterizedTest(name = "GET /users/{0} -> очікуване ім'я ''{1}''")
    @CsvSource({
            "1, Leanne Graham",
            "2, Ervin Howell"
    })
    @Story("Отримання користувача")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("API-01: Параметризоване отримання користувача за ID (GET 200)")
    @Description("Перевіряє статус-код 200 та коректність полів id, name, email у JSON-відповіді.")
    public void testGetUserByIdParameterized(int userId, String expectedName) {
        getUserById(userId)
                .then()
                .statusCode(200)
                .body("id", equalTo(userId))
                .body("name", equalTo(expectedName))
                .body("email", notNullValue());
    }

    @Test
    @Story("Створення користувача")
    @Severity(SeverityLevel.CRITICAL)
    @DisplayName("API-02: Створення нового користувача (POST 201)")
    @Description("Перевіряє створення ресурсу, статус-код 201 Created та повернення створених полів.")
    public void testCreateUser() {
        createUser("Maksym Bondar", "maksym.qa@techstore.ua")
                .then()
                .statusCode(201)
                .body("name", equalTo("Maksym Bondar"))
                .body("email", equalTo("maksym.qa@techstore.ua"))
                .body("id", notNullValue());
    }

    @Test
    @Story("Негативний сценарій API")
    @Severity(SeverityLevel.NORMAL)
    @DisplayName("API-03: Запит неіснуючого користувача повертає 404 Not Found")
    @Description("Негативний тест: перевіряє отримання коду 404 та порожнього JSON для неіснуючого ID.")
    public void testGetNonExistentUserReturns404() {
        getUserById(9999)
                .then()
                .statusCode(404)
                .body(equalTo("{}"));
    }
}
