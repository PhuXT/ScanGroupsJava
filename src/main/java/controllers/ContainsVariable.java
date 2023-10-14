package controllers;

public class ContainsVariable {

    // Scan Infor Chrome
    public static int threadScanInforGroupsChrome = 12;
    public static int uidCheck = 30;
    public static int sleepChrome = 5;

    // ScanUID

    public static int threadRequestScanUID = 100;
    public static int numberPageGetUID = 50;
    public static int minDelayScanUID = 5000;
    public static int maxDelayScanUID = 40000;
    public static boolean isPublic = true;
    public static boolean useProxyScanUID = false;
    public static int countUID = 30;

    // Scan Infor Groups

    public static boolean useRandomUserAgentScanInfor = false;
    public static int threadRequestScanInforGroups = 1000;
    public static int memberCountInGroups = 8000;
    public static int count_UIDCheck = 11500;
    public static int minDelayScanInfor = 500;
    public static int maxDelayScamInfor = 1500;
    public static int countMembersGetName = 50000;

    // Claim Groups
    public static boolean useRandomUserAgentClaimGroups = false;
    public static boolean usePRoxyClaimGroups = true;
    public static int threadRequestJoinAndClaimGroups = 500;
    public static int numberOfGroupsNeededToJoin = 6;
    public static int minDelay = 5000;
    public static int maxDelay = 10000;

    // GetToken
    public static boolean useRandomUserAgentGetToken = false;

    //
    public static String chromeriverURL = "D:\\Driver\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe";
}
