package com.learning.qa.utils;

import com.learning.qa.api.ApiClient;
import io.restassured.response.Response;

import java.util.*;

public class UserUtils {

    // Получить список всех ID пользователей из ответа listUsers
    public static List<Integer> extractUserIds(Response response) {
        List<Integer> ids = new ArrayList<>();
        List<Map<String, Object>> data = response.jsonPath().getList("data");
        for (Map<String, Object> user : data) {
            ids.add((Integer) user.get("id"));
        }
        return ids;
    }

    // Проверить, все ли ID уникальны
    public static boolean areIdsUnique(List<Integer> ids) {
        // реализуй через Set: если size set'а != size list'а — есть дубликаты
        Set<Integer> set = new HashSet<>();
        set.addAll(ids);
        if(ids.size()==set.size()){
            return true;
        } else {return false;}
    }

    // Собрать Map<id, firstName> из ответа
    public static Map<Integer, String> extractIdToNameMap(Response response) {
        Map<Integer, String> result = new HashMap<>();
        List<Map<String, Object>> data = response.jsonPath().getList("data");
        for(Map<String, Object> user:data){
             result.put((Integer) user.get("id"), (String) user.get("first_name"));
        }

        return  result;

    }
}