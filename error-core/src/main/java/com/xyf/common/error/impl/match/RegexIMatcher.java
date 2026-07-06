package com.xyf.common.error.impl.match;

import com.xyf.common.error.match.MatchContext;
import com.xyf.common.error.match.IMatcher;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 正则匹配
 */
@Slf4j
public class RegexIMatcher implements IMatcher {

    private static volatile boolean namedGroupsWarned = false;

    @Override
    public MatchContext match(String rule, String value) {
        Pattern pattern = Pattern.compile(rule);
        Matcher regexMatcher = pattern.matcher(value);
        if (regexMatcher.find()) {
            MatchContext matchContext = MatchContext.success();
            // 判断捕获组个数
            if (regexMatcher.groupCount() == 1) {
                // 原始值整体是第一个捕获组
                return matchContext;
            }
            // 获取捕获组（修复 off-by-one：i <= regexMatcher.groupCount()）
            List<String> catchArgumentList = new ArrayList<>();
            for (int i = 1; i <= regexMatcher.groupCount(); i++) {
                catchArgumentList.add(regexMatcher.group(i));
            }
            matchContext.setCatchArgumentList(catchArgumentList);
            // 获取捕获组的参数名称（反射，JDK 9+ 可能需要 --add-opens）
            try {
                Field namedGroupsField = Pattern.class.getDeclaredField("namedGroups");
                namedGroupsField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, Integer> namedGroups = (Map<String, Integer>) namedGroupsField.get(pattern);
                if (MapUtils.isNotEmpty(namedGroups)) {
                    Map<String, String> catchArgumentMap = new HashMap<>(namedGroups.size());
                    namedGroups.keySet().forEach(key -> catchArgumentMap.put(key, regexMatcher.group(key)));
                    matchContext.setCatchArgumentMap(catchArgumentMap);
                }
            } catch (Exception e) {
                if (!namedGroupsWarned) {
                    namedGroupsWarned = true;
                    log.warn("RegexMatcher: Failed to access Pattern.namedGroups via reflection. " +
                            "Named capture groups will not be available. " +
                            "For JDK 9+, add --add-opens java.base/java.util.regex=ALL-UNNAMED if needed.", e);
                }
                return MatchContext.success();
            }
            return matchContext;
        }
        return MatchContext.failed();
    }
}