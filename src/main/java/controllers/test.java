package controllers;


    public static void main(String[] args) {
        String jsonText = "{\r\n" + //
                "   \"data\": [\r\n" + //
                "      {\r\n" + //
                "         \"name\": \"Josely Isabel Cubillan\",\r\n" + //
                "         \"id\": \"100009103612560\"\r\n" + //
                "      },\r\n" + //
                "      {\r\n" + //
                "         \"name\": \"Fernando R. M. Cubillan\",\r\n" + //
                "         \"id\": \"100005145254903\"\r\n" + //
                "      }\r\n" + //
                "   ],\r\n" + //
                "   \"paging\": {\r\n" + //
                "      \"cursors\": {\r\n" + //
                "         \"before\": \"QVFIUndGdzhacXVvZA3JwNThuUkxEem5ScUtXaUFjU3FHZAXFNT05xdjNoRzlHOGFnLUEyeGN1eDBXb3JDVG1rUEpjWWdMQ2pSN2hITHVBNVN3VFQwUTItV3V3\",\r\n"
                + //
                "         \"after\": \"QVFIUnB0TGk2b0ZACR3FmTGJIMWNDZA0lqckUyQUpKeXlRd0lkSnhqYkZAhQVZACMUV2dG1ON3k1OXJvN1F0NDB4NGlNNTlhWEFLenlWMnk0ZA0NwTkVBbVkxaVFR\"\r\n"
                + //
                "      }\r\n" + //
                "   },\r\n" + //
                "   \"__fb_trace_id__\": \"H8ocEIfr55A\",\r\n" + //
                "   \"__www_request_id__\": \"AWKwA7TtGKMCqQ5b-rTOIMd\"\r\n" + //
                "}";

        // Phân tích cú pháp JSON
        JSONObject jsonData = new JSONObject(jsonText);

        // Lấy dữ liệu "id" và "member_count"
        JSONArray dataArray = jsonData.getJSONArray("data");
        JSONArray avd = dataArray.getJSONArray("data");

        // In dữ liệu ra màn hình
        System.out.println("ID: " + avd);

    }
}