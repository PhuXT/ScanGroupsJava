package controllers;

public class test {
    public static void main(String[] args) {

        String url = "<a href=\"/a/group/join/?button_id=u_0_h_AK&amp;group_id=1023269578210106&amp;is_inline&amp;show_text=1&amp;s_show_text&amp;pending_request_dom_id&amp;is_text_only=1&amp;eav=AfZMhqM0gjjPeX_gJN63bwwq-VU8MWKNfbEBu2Jezbg9o5SLsuPkgTfZszjSKLLpO7Y&amp;av=100028143840029&amp;gfid=AQBOoiSeocq_tCDTV3M&amp;paipv=0&amp;refid=46\" class=\"y ba ck z\" rel=\"async-post\" id=\"u_0_h_AK\"><span class=\"cl\">Tham gia</span></a>";
        String a = url.substring(url.indexOf("group_id=") + 9, url.indexOf("&amp;is_inline"));
        System.out.println(a);

    }
}