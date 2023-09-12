package controllers;

public class ContainsVariable {

    // Scan Infor Chrome
    public static int threadScanInforGroupsChrome = 12;
    public static int uidCheck = 30;
    public static int sleepChrome = 5;

    // ScanUID
    public static int threadRequestScanUID = 78;
    public static int numberPageGetUID = 15;
    public static int minDelayScanUID = 5000;
    public static int maxDelayScanUID = 30000;
    public static boolean isPublic = false;

    // Scan Infor Groups
    public static int threadRequestScanInforGroups = 16;
    public static int memberCountInGroups = 5000;
    public static int count_UIDCheck = 200;
    public static int minDelayScanInfor = 100;
    public static int maxDelayScamInfor = 900;

    // Claim Groups
    public static int threadRequestJoinAndClaimGroups = 200;
    public static int numberOfGroupsNeededToJoin = 10;
    public static int minDelay = 10000;
    public static int maxDelay = 40000;

    //
    public static String chromeriverURL = "D:\\Driver\\chromedriver-win64\\chromedriver-win64\\chromedriver.exe";
}
