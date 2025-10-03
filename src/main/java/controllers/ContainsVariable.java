package controllers;

import java.util.ArrayList;

public class ContainsVariable {

    // Scan Infor Chrome
    public static int threadScanInforGroupsChrome = 382;
    public static int uidCheck = 30;
    public static int sleepChrome = 5;

    // DataBase Infos
    public static String url = "dbc:sqlserver://localhost:1433;databaseName=MyDatabase";
    public static String serverName = "60";
    public static String port = "60";
    public static String DB_Name = "60";

    public static String userName = "sa";
    public static String passWord = "PVP123456";

    // ScanUID

    public static int threadRequestScanUID = 1000;
    public static int numberPageGetUID = 6;
    public static int minDelayScanUIDNyKeyWords = 3000;
    public static int maxDelayScanUIDNyKeyWords = 5000;

    public static int minDelayScanUID = 13000;
    public static int maxDelayScanUID = 25000;
    public static boolean isPublic = false;
    public static boolean useProxyScanUID = false;
    public static int countUID = 60;
    public static int countKeyWordCheck = 18;
    public static int membersCountClaimUIDProfile = 1000;

    // United States
    // Ukraina
    // France
    // Tong Hop
    // Vietnam
    // Italia
    // Thailand
    // Ethiopia
    // Mexico
    // Peru
    // Indonesia
    // Bồ đào nha
    // Germany
    // Japan
    // Inia
    // UK
    // Adrabia Saudi
    // Poland
    // Tanzania
    // Korea
    // Malaysia
    // Nga
    public static String locations = "Korea";

    // Scan Infor Groups

    public static boolean useRandomUserAgentScanInfor = false;
    public static int threadRequestScanInforGroups = 1000;
    public static int memberCountInGroups = 10000;
    public static int count_UIDCheck = 15000;
    public static int count_UIDCheck2 = 2000;

    public static int minDelayScanInfor = 2000;
    public static int maxDelayScamInfor = 5000;
    public static int countMembersGetName = 50000;

    // Out Groups
    public static int minDelayOut = 300000;
    public static int maxDelayOut = 600000;

    // Claim Groups
    public static boolean useRandomUserAgentClaimGroups = false;
    public static boolean usePRoxyClaimGroups = false;
    public static int threadRequestJoinAndClaimGroups = 3;
    public static int numberOfGroupsNeededToJoin = 15;
    public static int minDelayClaimAdmin = 3000;
    public static int maxDelayClaimAdmin = 15000;

    public static int minDelayJoin = 5000;
    public static int maxDelayJoin = 40000;

    // GetToken
    public static boolean useRandomUserAgentGetToken = false;

    //
    public static String chromeriverURL = "D:\\Driver\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe";

    // Owner
    public static String AdminVNBe = "61563318833770";
    public static String AdminGlobalTinyAll = "61560700417231";

    // public static String AdminBackupAll1 = "61551674947313"; Hihi
    public static String AdminBackupAll1 = "61566380914192";

    public static String AdminBackupAll2 = "61560183917318";
    public static String AdminBackupAll3 = "100058909847334";
    public static String AdminBackupAll4 = "100010096576195"; // PVP

    public static String AdminAll = "61562867320304"; // mới all2
    public static String AdminVNAll = "61566158050067";
    // public static String AdminVNAll = "61557988473386";Cũ Admin VN

    public static String AdminUS_EU = "61558173478737";
    public static String AdminUS_Latin = "61558390671107";
    public static String AdminAsia = "61560301811556";
    public static String AdminIndonexia = "61560506073162";
    public static String AdminThailand = "61560583350061";
    public static String AdminPhilip = "61558557785100";

    // 61567019992038 : admin group 3
    // 61567800637716 :Admin Group support
    // 61567862495470: Beyond Boundaries

    public static String TU_CHOI_SAI_SU_THAT = "POST_CONTAINS_CONTENT_RATED_BY_3PFC_AS_MISINFO";

    public static String TU_CHOI_LINK = "POST_CONTAINS_LINK";

    // -----------------------------auto assitan POST

    public static String AUTO_POST_RESHARED_FROM_OUTSIDE_GROUP = "{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":null,\"condition_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"condition_type\":\"POST_RESHARED_FROM_OUTSIDE_GROUP\",\"enabled_by_source\":\"DEFAULT\"}";
    public static String AUTO_POST_CONTAINS_KEYWORDS = "{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"DECLINE_PENDING_POST\"}],\"command_id\":null,\"condition_operator_type\":\"CONDITION_OR\",\"conditions\":[{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":null,\"condition_input\":{\"input_type\":\"ARRAY_OF_STRING\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[\"true\"],\"string_input\":null},\"condition_type\":\"POST_CONTAINS_KEYWORDS\",\"enabled_by_source\":\"DEFAULT\"}";
    public static String AUTO_POST_AUTHOR_HAS_PROFILE_PHOTO = "{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":null,\"condition_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":true,\"string_array_input\":[],\"string_input\":null},\"condition_type\":\"POST_AUTHOR_HAS_PROFILE_PHOTO\",\"enabled_by_source\":\"DEFAULT\"}";
    public static String AUTO_POST_CONTAINS_GIVEN_LINKS = "{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":null,\"condition_input\":{\"input_type\":\"NO_INPUT\"},\"condition_type\":\"POST_CONTAINS_GIVEN_LINKS\",\"enabled_by_source\":\"DEFAULT\"}";
    public static String AUTO_POST_CONTAINS_LINK = "{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":null,\"condition_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":false,\"string_array_input\":[],\"string_input\":null},\"condition_type\":\"POST_CONTAINS_LINK\",\"enabled_by_source\":\"DEFAULT\"}";
    public static String AUTO_POST_SAI_SU_THAT = "{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":null,\"condition_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"condition_type\":\"POST_CONTAINS_CONTENT_RATED_BY_3PFC_AS_MISINFO\",\"enabled_by_source\":\"DEFAULT\"}";
    // COUNT_THANH_VIEN_REPORT
    public static String AUTO_POST_AUTHOR_REPORTED_COUNT = "{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":null,\"condition_input\":{\"input_type\":\"INT\",\"int_array_input\":[],\"int_input\":COUNT_THANH_VIEN_REPORT,\"negate_input\":false,\"string_array_input\":[],\"string_input\":null},\"condition_type\":\"POST_AUTHOR_REPORTED_COUNT\",\"enabled_by_source\":\"DEFAULT\"}";

    // COUNT_KY_TU_BAI_VIET
    public static String AUTO_POST_HAS_MORE_THAN_N_CHARACTERS = "{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":null,\"condition_input\":{\"input_type\":\"INT\",\"int_array_input\":[],\"int_input\":COUNT_KY_TU_BAI_VIET,\"negate_input\":true,\"string_array_input\":[],\"string_input\":null},\"condition_type\":\"POST_HAS_MORE_THAN_N_CHARACTERS\"";

    // COUNT_THANG_THAM_GIA
    public static String AUTO_POST_AUTHOR_AGE = "{\"actions\":[{\"action_id\":null,\"action_input\":{\"input_type\":\"NO_INPUT\",\"int_array_input\":[],\"int_input\":null,\"negate_input\":null,\"string_array_input\":[],\"string_input\":null},\"action_type\":\"SHARE_FEEDBACK_FOR_POST\"}],\"condition_id\":null,\"condition_input\":{\"input_type\":\"INT\",\"int_array_input\":[],\"int_input\":COUNT_THANG_THAM_GIA,\"negate_input\":true,\"string_array_input\":[],\"string_input\":null},\"condition_type\":\"POST_AUTHOR_AGE\",\"enabled_by_source\":\"DEFAULT\"}";

    // =========================================Lên lịch đăng bài
    public static int COUNT_POST = 4;
    public static String text = "Welcome to the group! We're glad to have you here.";
    public static String time = "06";

    // ================================ đường dẫn file lên lịch
    public static String URL_Auto_Sua_Bai_Len_Lich_IMG = "C:\\Users\\love\\Pictures\\Indonesia Bán nhóm";

}
