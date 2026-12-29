package com.jxust.grade.security;

import com.jxust.grade.common.BusinessException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 简化版 JWT 工具：Header + Payload + HS256 签名
 */
@Component
public class JwtUtil {

    private static final String HEADER = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
    private static final Pattern P = Pattern.compile("\"(\\w+)\":\"?([^\",}]*)\"?");

    @Value("${app.jwt.secret}")
    private String secret;

    @Value("${app.jwt.expire-hours:12}")
    private long expireHours;

    public String createToken(LoginUser user) {
        long exp = System.currentTimeMillis() / 1000 + expireHours * 3600;
        String payload = "{\"uid\":" + user.getUserId()
                + ",\"username\":\"" + user.getUsername() + "\""
                + ",\"realName\":\"" + user.getRealName() + "\""
                + ",\"role\":\"" + user.getRole() + "\""
                + ",\"refId\":" + (user.getRefId() == null ? 0 : user.getRefId())
                + ",\"exp\":" + exp + "}";
        String content = b64(HEADER) + "." + b64(payload);
        return content + "." + sign(content);
    }

    public LoginUser parse(String token) {
        try {
            String[] parts = token.split("\\.");
            if (parts.length != 3) {
                throw new BusinessException(401, "登录凭证格式错误");
            }
            String content = parts[0] + "." + parts[1];
            if (!sign(content).equals(parts[2])) {
                throw new BusinessException(401, "登录凭证已失效");
            }
            String json = new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8);
            long exp = Long.parseLong(extract(json, "exp"));
            if (exp * 1000 < System.currentTimeMillis()) {
                throw new BusinessException(401, "登录已过期，请重新登录");
            }
            LoginUser user = new LoginUser();
            user.setUserId(Long.parseLong(extract(json, "uid")));
            user.setUsername(extract(json, "username"));
            user.setRealName(extract(json, "realName"));
            user.setRole(extract(json, "role"));
            user.setRefId(Long.parseLong(extract(json, "refId")));
            return user;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException(401, "登录凭证解析失败");
        }
    }

    private String extract(String json, String key) {
        Matcher m = P.matcher(json);
        while (m.find()) {
            if (key.equals(m.group(1))) {
                return m.group(2);
            }
        }
        throw new BusinessException(401, "登录凭证缺少字段：" + key);
    }

    private String b64(String text) {
        return Base64.getUrlEncoder().withoutPadding()
                .encodeToString(text.getBytes(StandardCharsets.UTF_8));
    }

    private String sign(String content) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(content.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new BusinessException("签名失败");
        }
    }
}
