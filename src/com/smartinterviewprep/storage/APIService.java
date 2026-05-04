package com.smartinterviewprep.storage;
import java.net.*;
import java.io.*;
import java.util.*;
import org.json.JSONArray;
import org.json.JSONObject;

import com.smartinterviewprep.model.Question;

public class APIService {

    public static int getCategoryId(String category) {
    switch (category) {
        case "Java":
        case "Python":
        case "C++":
        case "Web":
            return 18; // Computer Science

        case "Aptitude":
            return 9; // General Knowledge

        case "DSA":
            return 18;

        default:
            return 18;
    }
}
public static List<Question> fetchQuestions(String category) {

    List<Question> list = new ArrayList<>();

    try {
        int catId = getCategoryId(category);

        Thread.sleep(1000);

        URL url = new URL("https://opentdb.com/api.php?amount=10&type=multiple&category=" + catId);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream()));

        StringBuilder response = new StringBuilder();
        String line;

        while ((line = br.readLine()) != null) {
            response.append(line);
        }

        String json = response.toString();
        System.out.println("RAW JSON:\n" + json);

        

        // ✅ USE JSON PARSING (NOT STRING SPLIT)
        org.json.JSONObject obj = new org.json.JSONObject(json);
        org.json.JSONArray results = obj.getJSONArray("results");

        System.out.println("Response Code: " + obj.getInt("response_code"));

        for (int i = 0; i < results.length(); i++) {

            org.json.JSONObject q = results.getJSONObject(i);

            String question = clean(q.getString("question"));
            String correct = clean(q.getString("correct_answer"));

            org.json.JSONArray incorrectArr = q.getJSONArray("incorrect_answers");

            List<String> options = new ArrayList<>();
            options.add(correct);

            for (int j = 0; j < incorrectArr.length(); j++) {
                options.add(clean(incorrectArr.getString(j)));
            }

            Collections.shuffle(options);

            list.add(new Question(
                    category,
                    question,
                    options.get(0),
                    options.get(1),
                    options.get(2),
                    options.get(3),
                    correct));
        }

        System.out.println("Questions loaded: " + list.size()); // ✅ HERE

    } catch (Exception e) {
        e.printStackTrace();
    }

    return list;
}

    private static String extract(String text, String start, String end) {
        int s = text.indexOf(start);
        if (s == -1)
            return "";

        s += start.length();

        int e = text.indexOf(end, s);
        if (e == -1)
            return "";

        return text.substring(s, e);
    }

    private static String clean(String text) {
        return text.replace("&quot;", "\"")
                .replace("&#039;", "'")
                .replace("&amp;", "&");
    }

}