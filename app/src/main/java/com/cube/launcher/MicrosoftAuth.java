package com.cube.launcher;
import org.json.*;
import java.net.URLEncoder;
public class MicrosoftAuth {
    static final String BASE = "https://login.microsoftonline.com/consumers/oauth2/v2.0/";
    static String enc(String s) throws Exception { return URLEncoder.encode(s, "UTF-8"); }
    public static JSONObject startDeviceCode(String clientId) throws Exception {
        String r = Net.request("POST", BASE + "devicecode",
            "client_id=" + enc(clientId) + "&scope=" + enc("XboxLive.signin offline_access"),
            "application/x-www-form-urlencoded", null);
        return new JSONObject(r);
    }
    public static Account finish(String clientId, JSONObject dc) throws Exception {
        long end = System.currentTimeMillis() + dc.getLong("expires_in") * 1000;
        int interval = dc.optInt("interval", 5);
        String msToken = null;
        while (System.currentTimeMillis() < end) {
            Thread.sleep(interval * 1000L);
            JSONObject t = new JSONObject(Net.request("POST", BASE + "token",
                "grant_type=" + enc("urn:ietf:params:oauth:grant-type:device_code") + "&client_id=" + enc(clientId)
                + "&device_code=" + enc(dc.getString("device_code")), "application/x-www-form-urlencoded", null));
            if (t.has("access_token")) { msToken = t.getString("access_token"); break; }
            String err = t.optString("error");
            if (err.equals("authorization_pending")) continue;
            if (err.equals("slow_down")) { interval += 5; continue; }
            throw new Exception("Auth error: " + err);
        }
        if (msToken == null) throw new Exception("Timeout");
        JSONObject xbl = new JSONObject(Net.request("POST", "https://user.auth.xboxlive.com/user/authenticate",
            new JSONObject().put("Properties", new JSONObject().put("AuthMethod", "RPS")
                .put("SiteName", "user.auth.xboxlive.com").put("RpsTicket", "d=" + msToken))
                .put("RelyingParty", "http://auth.xboxlive.com").put("TokenType", "JWT").toString(),
            "application/json", null));
        String uhs = xbl.getJSONObject("DisplayClaims").getJSONArray("xui").getJSONObject(0).getString("uhs");
        JSONObject xsts = new JSONObject(Net.request("POST", "https://xsts.auth.xboxlive.com/xsts/authorize",
            new JSONObject().put("Properties", new JSONObject().put("SandboxId", "RETAIL")
                .put("UserTokens", new JSONArray().put(xbl.getString("Token"))))
                .put("RelyingParty", "rp://api.minecraftservices.com/").put("TokenType", "JWT").toString(),
            "application/json", null));
        JSONObject mc = new JSONObject(Net.request("POST", "https://api.minecraftservices.com/authentication/login_with_xbox",
            new JSONObject().put("identityToken", "XBL3.0 x=" + uhs + ";" + xsts.getString("Token")).toString(),
            "application/json", null));
        String access = mc.getString("access_token");
        JSONObject prof = new JSONObject(Net.request("GET", "https://api.minecraftservices.com/minecraft/profile", null, null, access));
        Account a = new Account(); a.type = "microsoft"; a.token = access;
        a.name = prof.getString("name");
        String id = prof.getString("id");
        a.uuid = id.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5");
        return a;
    }
}
