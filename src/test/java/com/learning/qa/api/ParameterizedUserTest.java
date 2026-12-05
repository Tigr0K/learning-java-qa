package com.learning.qa.api;

import com.learning.qa.BaseTest;
import com.learning.qa.utils.UserUtils;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.converter.ConvertWith;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import javax.xml.transform.Result;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.stream.Stream;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;

public class ParameterizedUserTest extends BaseTest {
    @ParameterizedTest
    @ValueSource(ints = {2, 7, 8, 9, 10})
    void shouldGetExistingUser(Integer intIds) {
        api.getUser(intIds)
                .then()
                .statusCode(200)
                .body("data.id", equalTo(intIds));
    }

    @ParameterizedTest
    @CsvSource({
            "2, Janet, Weaver",
            "7, Michael, Lawson",
            "8, Lindsay, Ferguson"
    })
    void shouldGetUserWithCorrectName(int id, String firstName, String lastName) {
        api.getUser(id)
                .then()
                .statusCode(200)
                .body("data.id", equalTo(id))
                .body("data.first_name", equalTo(firstName))
                .body("data.last_name", equalTo(lastName));
    }

    @ParameterizedTest
    @MethodSource("missingUsers")
    void shouldReturn404ForMissingUser(int userId) {
        api.getUser(userId)
                .then()
                .statusCode(404);
    }

    @ParameterizedTest
    @MethodSource("diffUsers")
    void shouldDifferentResult(UserTestCase data) {
        api.getUser(data.id())
                .then()
                .statusCode(data.expectedStatus())
                .body("data.first_name", equalTo(data.expectedFirstName()));
    }

    @Test
    @DisplayName("Тест по пройденным коллекциям")
    void collectionTest(){
        Response response =  api.listUsers(1,12);
        List<Integer> list = UserUtils.extractUserIds(response);
        Map<Integer, String> map = UserUtils.extractIdToNameMap(response);
        assert(list.size()>0);
        assert (UserUtils.areIdsUnique(list));
        for(Map.Entry<Integer, String> entr:map.entrySet()){
            assert (entr.getValue().length()>0);
        }
    }

    static Stream<Integer> missingUsers() {
        return Stream.of(-100, 98888, 0, Integer.MAX_VALUE);
    }

    static Stream<UserTestCase> diffUsers() {
        return Stream.of(
                new UserTestCase(2, 200, "Janet"),
                new UserTestCase(999, 404, "")
        );
    }
}
