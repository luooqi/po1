package org.example.zufangzi.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.example.zufangzi.entity.WeChatUser;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/**
 * 微信OAuth2.0工具类
 */
@Component
public class WeChatOAuthUtil {
    
    @Value("${wechat.appid}")
    private String appId;
    
    @Value("${wechat.appsecret}")
    private String appSecret;
    
    @Value("${wechat.redirect.uri}")
    private String redirectUri;
    
    private static final String AUTHORIZE_URL = "https://open.weixin.qq.com/connect/oauth2/authorize";
    private static final String ACCESS_TOKEN_URL = "https://api.weixin.qq.com/sns/oauth2/access_token";
    private static final String USER_INFO_URL = "https://api.weixin.qq.com/sns/userinfo";
    
    /**
     * 获取微信授权登录URL
     * @param state 重定向后会带上state参数，开发者可以填写a-zA-Z0-9的参数值，最多128字节
     * @return 授权URL
     */
    public String getAuthorizeUrl(String state) {
        try {
            String encodedRedirectUri = URLEncoder.encode(redirectUri, StandardCharsets.UTF_8.toString());
            return AUTHORIZE_URL + "?appid=" + appId +
                    "&redirect_uri=" + encodedRedirectUri +
                    "&response_type=code" +
                    "&scope=snsapi_userinfo" +
                    "&state=" + state +
                    "#wechat_redirect";
        } catch (Exception e) {
            throw new RuntimeException("生成微信授权URL失败", e);
        }
    }
    
    /**
     * 通过code获取access_token
     * @param code 授权码
     * @return access_token信息的JSON字符串
     */
    public String getAccessToken(String code) {
        String url = ACCESS_TOKEN_URL + "?appid=" + appId +
                "&secret=" + appSecret +
                "&code=" + code +
                "&grant_type=authorization_code";
        
        return sendHttpRequest(url);
    }
    
    /**
     * 通过access_token获取用户信息
     * @param accessToken 访问令牌
     * @param openId 用户openid
     * @return 用户信息
     */
    public WeChatUser getUserInfo(String accessToken, String openId) {
        String url = USER_INFO_URL + "?access_token=" + accessToken +
                "&openid=" + openId +
                "&lang=zh_CN";
        
        String response = sendHttpRequest(url);
        return parseUserInfo(response);
    }
    
    /**
     * 发送HTTP请求
     * @param urlString 请求URL
     * @return 响应内容
     */
    private String sendHttpRequest(String urlString) {
        try {
            URL url = new URL(urlString);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            
            int responseCode = connection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream(), StandardCharsets.UTF_8));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();
                return response.toString();
            } else {
                throw new RuntimeException("HTTP请求失败，响应码: " + responseCode);
            }
        } catch (IOException e) {
            throw new RuntimeException("发送HTTP请求失败", e);
        }
    }
    
    /**
     * 解析用户信息JSON
     * @param jsonString JSON字符串
     * @return 微信用户信息
     */
    private WeChatUser parseUserInfo(String jsonString) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(jsonString);
            
            // 检查是否有错误
            if (jsonNode.has("errcode")) {
                throw new RuntimeException("获取用户信息失败: " + jsonNode.get("errmsg").asText());
            }
            
            WeChatUser user = new WeChatUser();
            user.setOpenid(jsonNode.get("openid").asText());
            user.setNickname(jsonNode.get("nickname").asText());
            user.setSex(jsonNode.get("sex").asText());
            user.setProvince(jsonNode.get("province").asText());
            user.setCity(jsonNode.get("city").asText());
            user.setCountry(jsonNode.get("country").asText());
            user.setHeadimgurl(jsonNode.get("headimgurl").asText());
            
            if (jsonNode.has("unionid")) {
                user.setUnionid(jsonNode.get("unionid").asText());
            }
            
            return user;
        } catch (Exception e) {
            throw new RuntimeException("解析用户信息失败", e);
        }
    }
    
    /**
     * 解析access_token响应
     * @param jsonString JSON字符串
     * @return JsonNode对象
     */
    public JsonNode parseAccessTokenResponse(String jsonString) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode jsonNode = mapper.readTree(jsonString);
            
            // 检查是否有错误
            if (jsonNode.has("errcode")) {
                throw new RuntimeException("获取access_token失败: " + jsonNode.get("errmsg").asText());
            }
            
            return jsonNode;
        } catch (Exception e) {
            throw new RuntimeException("解析access_token响应失败", e);
        }
    }
}