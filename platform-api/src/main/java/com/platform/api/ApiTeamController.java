package com.platform.api;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.platform.annotation.IgnoreAuth;
import com.platform.util.ApiBaseAction;
import com.platform.utils.ResourceUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "世界杯主队专区")
@RestController
@RequestMapping("/api/team")
public class ApiTeamController extends ApiBaseAction {

    @IgnoreAuth
    @ApiOperation(value = "世界杯主队专区数据")
    @PostMapping("world-cup")
    public Object worldCup() {
        Map<String, Object> result = new HashMap<String, Object>();

        List<Map<String, Object>> teams = new ArrayList<Map<String, Object>>();
        teams.add(team("阿根廷", "ARG", "蓝白军团，冠军信仰", "#75aadb", "#ffffff", "#f6c343", "★★★", "sky"));
        teams.add(team("巴西", "BRA", "桑巴足球，五星荣耀", "#f7d117", "#169b62", "#244aa5", "★★★★★", "diamond"));
        teams.add(team("法国", "FRA", "高卢雄鸡，锋线出击", "#2457a6", "#ffffff", "#d9272e", "★★", "stripe"));
        teams.add(team("英格兰", "ENG", "三狮军团，热血主场", "#ffffff", "#c8102e", "#203a70", "★", "cross"));
        teams.add(team("葡萄牙", "POR", "红绿战袍，巨星同款", "#d4202f", "#006b3f", "#ffd34d", "★", "half"));
        teams.add(team("德国", "GER", "黑白经典，冠军底色", "#222222", "#ffffff", "#dd0000", "★★★★", "classic"));

        Map<String, Object> goodsMap = new HashMap<String, Object>();
        goodsMap.put("阿根廷", goods(
                good("阿根廷主场球衣", "冠军蓝白", "￥199", "10号可定制"),
                good("阿根廷助威围巾", "看球必备", "￥59", "蓝白针织"),
                good("10号球迷纪念T恤", "人气爆款", "￥99", "世界杯纪念")
        ));
        goodsMap.put("巴西", goods(
                good("巴西主场球衣", "五星桑巴", "￥189", "黄绿经典"),
                good("巴西球迷渔夫帽", "亮眼黄绿", "￥49", "看台穿搭"),
                good("巴西训练足球", "街头球感", "￥129", "耐磨训练")
        ));
        goodsMap.put("法国", goods(
                good("法国主场球衣", "深蓝战袍", "￥199", "锋线同款"),
                good("法国队徽胸针", "精致收藏", "￥29", "金属徽章"),
                good("法国助威围巾", "主场氛围", "￥59", "蓝白红")
        ));
        goodsMap.put("英格兰", goods(
                good("英格兰白色球衣", "三狮经典", "￥179", "简洁主场"),
                good("英格兰球迷帽", "复古看台", "￥45", "日常百搭"),
                good("英格兰助威旗", "比赛日装备", "￥35", "宿舍可挂")
        ));
        goodsMap.put("葡萄牙", goods(
                good("葡萄牙红绿球衣", "巨星同款", "￥199", "热血战袍"),
                good("葡萄牙7号T恤", "球迷收藏", "￥109", "经典号码"),
                good("葡萄牙围巾", "热血红绿", "￥59", "助威神器")
        ));
        goodsMap.put("德国", goods(
                good("德国白色球衣", "经典黑白", "￥179", "冠军底色"),
                good("德国队训练外套", "硬朗风格", "￥229", "秋冬可穿"),
                good("德国球迷徽章", "纪念收藏", "￥25", "背包点缀")
        ));

        result.put("teams", teams);
        result.put("goodsMap", goodsMap);
        result.put("defaultTeam", "阿根廷");
        return toResponseSuccess(result);
    }

    @IgnoreAuth
    @ApiOperation(value = "真实实时积分榜")
    @PostMapping("standings")
    public Object standings(@RequestParam(value = "league", defaultValue = "39") Integer league,
                            @RequestParam(value = "season", defaultValue = "2025") Integer season) {
        String apiKey = getConfig("football.api.key");
        if (apiKey == null || apiKey.trim().length() == 0 || "YOUR_API_FOOTBALL_KEY".equals(apiKey.trim())) {
            return toResponseFail("请先在 platform.properties 配置 football.api.key");
        }

        String endpoint = getConfig("football.api.host");
        if (endpoint == null || endpoint.trim().length() == 0) {
            endpoint = "https://v3.football.api-sports.io";
        }

        try {
            String responseText = requestFootballApi(endpoint + "/standings?league=" + league + "&season=" + season, apiKey);
            JSONObject responseJson = JSONObject.parseObject(responseText);
            if (hasApiErrors(responseJson)) {
                return toResponseFail("API-FOOTBALL：" + apiErrorText(responseJson));
            }
            JSONArray responseArray = responseJson.getJSONArray("response");

            Map<String, Object> result = new HashMap<String, Object>();
            List<Map<String, Object>> rows = new ArrayList<Map<String, Object>>();

            if (responseArray != null && responseArray.size() > 0) {
                JSONObject leagueObj = responseArray.getJSONObject(0).getJSONObject("league");
                result.put("leagueName", leagueObj.getString("name"));
                result.put("country", leagueObj.getString("country"));
                result.put("logo", leagueObj.getString("logo"));
                result.put("season", leagueObj.getInteger("season"));

                JSONArray standingsGroups = leagueObj.getJSONArray("standings");
                if (standingsGroups != null) {
                    for (int i = 0; i < standingsGroups.size(); i++) {
                        JSONArray group = standingsGroups.getJSONArray(i);
                        if (group == null) {
                            continue;
                        }
                        for (int j = 0; j < group.size(); j++) {
                            JSONObject item = group.getJSONObject(j);
                            JSONObject teamObj = item.getJSONObject("team");
                            JSONObject allObj = item.getJSONObject("all");
                            JSONObject goalsObj = allObj == null ? null : allObj.getJSONObject("goals");

                            Map<String, Object> row = new HashMap<String, Object>();
                            row.put("rank", item.getInteger("rank"));
                            row.put("teamName", teamObj == null ? "" : teamObj.getString("name"));
                            row.put("teamLogo", teamObj == null ? "" : teamObj.getString("logo"));
                            row.put("group", item.getString("group"));
                            row.put("points", item.getInteger("points"));
                            row.put("goalsDiff", item.getInteger("goalsDiff"));
                            row.put("form", item.getString("form"));
                            row.put("played", allObj == null ? 0 : allObj.getInteger("played"));
                            row.put("win", allObj == null ? 0 : allObj.getInteger("win"));
                            row.put("draw", allObj == null ? 0 : allObj.getInteger("draw"));
                            row.put("lose", allObj == null ? 0 : allObj.getInteger("lose"));
                            row.put("goalsFor", goalsObj == null ? 0 : goalsObj.getInteger("for"));
                            row.put("goalsAgainst", goalsObj == null ? 0 : goalsObj.getInteger("against"));
                            rows.add(row);
                        }
                    }
                }
            }

            result.put("league", league);
            result.put("rows", rows);
            result.put("updatedAt", String.valueOf(System.currentTimeMillis()));
            result.put("source", "API-FOOTBALL");
            return toResponseSuccess(result);
        } catch (Exception e) {
            return toResponseFail("实时积分获取失败：" + e.getMessage());
        }
    }

    @IgnoreAuth
    @ApiOperation(value = "世界杯淘汰赛树状图")
    @PostMapping("knockout")
    public Object knockout(@RequestParam(value = "league", defaultValue = "1") Integer league,
                           @RequestParam(value = "season", defaultValue = "2022") Integer season) {
        String apiKey = getConfig("football.api.key");
        if (apiKey == null || apiKey.trim().length() == 0 || "YOUR_API_FOOTBALL_KEY".equals(apiKey.trim())) {
            return toResponseFail("请先在 platform.properties 配置 football.api.key");
        }

        String endpoint = getConfig("football.api.host");
        if (endpoint == null || endpoint.trim().length() == 0) {
            endpoint = "https://v3.football.api-sports.io";
        }

        try {
            String responseText = requestFootballApi(endpoint + "/fixtures?league=" + league + "&season=" + season, apiKey);
            JSONObject responseJson = JSONObject.parseObject(responseText);
            if (hasApiErrors(responseJson)) {
                return toResponseFail("API-FOOTBALL：" + apiErrorText(responseJson));
            }
            JSONArray fixtures = responseJson.getJSONArray("response");

            List<Map<String, Object>> round16 = new ArrayList<Map<String, Object>>();
            List<Map<String, Object>> quarter = new ArrayList<Map<String, Object>>();
            List<Map<String, Object>> semi = new ArrayList<Map<String, Object>>();
            List<Map<String, Object>> third = new ArrayList<Map<String, Object>>();
            List<Map<String, Object>> finalRound = new ArrayList<Map<String, Object>>();
            Map<String, List<Map<String, Object>>> roundMap = new HashMap<String, List<Map<String, Object>>>();
            List<String> roundOrder = new ArrayList<String>();

            if (fixtures != null) {
                for (int i = 0; i < fixtures.size(); i++) {
                    JSONObject item = fixtures.getJSONObject(i);
                    JSONObject leagueObj = item.getJSONObject("league");
                    String round = leagueObj == null ? "" : leagueObj.getString("round");
                    Map<String, Object> match = fixtureMatch(item);

                    if (round == null) {
                        continue;
                    }
                    if (!roundMap.containsKey(round)) {
                        roundMap.put(round, new ArrayList<Map<String, Object>>());
                        roundOrder.add(round);
                    }
                    roundMap.get(round).add(match);

                    if (round.indexOf("Round of 16") >= 0) {
                        round16.add(match);
                    } else if (round.indexOf("Quarter") >= 0) {
                        quarter.add(match);
                    } else if (round.indexOf("Semi") >= 0) {
                        semi.add(match);
                    } else if (round.indexOf("3rd") >= 0 || round.indexOf("Third") >= 0) {
                        third.add(match);
                    } else if (round.indexOf("Final") >= 0) {
                        finalRound.add(match);
                    }
                }
            }

            sortMatches(round16);
            sortMatches(quarter);
            sortMatches(semi);
            sortMatches(third);
            sortMatches(finalRound);

            List<Map<String, Object>> dynamicRounds = new ArrayList<Map<String, Object>>();
            Collections.sort(roundOrder, new Comparator<String>() {
                @Override
                public int compare(String a, String b) {
                    Integer at = roundWeight(a);
                    Integer bt = roundWeight(b);
                    if (!at.equals(bt)) {
                        return at.compareTo(bt);
                    }
                    List<Map<String, Object>> aMatches = roundMap.get(a);
                    List<Map<String, Object>> bMatches = roundMap.get(b);
                    Long aTime = aMatches == null || aMatches.size() == 0 ? 0L : Long.valueOf(String.valueOf(aMatches.get(0).get("timestamp")));
                    Long bTime = bMatches == null || bMatches.size() == 0 ? 0L : Long.valueOf(String.valueOf(bMatches.get(0).get("timestamp")));
                    return aTime.compareTo(bTime);
                }
            });
            for (String roundName : roundOrder) {
                List<Map<String, Object>> matches = roundMap.get(roundName);
                sortMatches(matches);
                Map<String, Object> roundItem = new HashMap<String, Object>();
                roundItem.put("title", translateRoundName(roundName));
                roundItem.put("originalTitle", roundName);
                roundItem.put("matches", matches);
                dynamicRounds.add(roundItem);
            }

            Map<String, Object> result = new HashMap<String, Object>();
            result.put("league", league);
            result.put("season", season);
            result.put("title", season + "世界杯进程");
            result.put("rounds", dynamicRounds);
            result.put("round16", round16);
            result.put("quarter", quarter);
            result.put("semi", semi);
            result.put("third", third);
            result.put("finalRound", finalRound);
            result.put("updatedAt", String.valueOf(System.currentTimeMillis()));
            result.put("source", "API-FOOTBALL");
            return toResponseSuccess(result);
        } catch (Exception e) {
            return toResponseFail("淘汰赛数据获取失败：" + e.getMessage());
        }
    }

    private Map<String, Object> team(String name, String shortName, String slogan, String primaryColor,
                                     String secondaryColor, String accentColor, String stars, String pattern) {
        Map<String, Object> team = new HashMap<String, Object>();
        team.put("name", name);
        team.put("shortName", shortName);
        team.put("slogan", slogan);
        team.put("primaryColor", primaryColor);
        team.put("secondaryColor", secondaryColor);
        team.put("accentColor", accentColor);
        team.put("stars", stars);
        team.put("pattern", pattern);
        return team;
    }

    private Map<String, Object> good(String name, String tag, String price, String desc) {
        Map<String, Object> good = new HashMap<String, Object>();
        good.put("name", name);
        good.put("tag", tag);
        good.put("price", price);
        good.put("desc", desc);
        return good;
    }

    private List<Map<String, Object>> goods(Map<String, Object> one, Map<String, Object> two, Map<String, Object> three) {
        List<Map<String, Object>> list = new ArrayList<Map<String, Object>>();
        list.add(one);
        list.add(two);
        list.add(three);
        return list;
    }

    private Map<String, Object> fixtureMatch(JSONObject item) {
        JSONObject fixtureObj = item.getJSONObject("fixture");
        JSONObject teamsObj = item.getJSONObject("teams");
        JSONObject goalsObj = item.getJSONObject("goals");
        JSONObject scoreObj = item.getJSONObject("score");
        JSONObject homeObj = teamsObj == null ? null : teamsObj.getJSONObject("home");
        JSONObject awayObj = teamsObj == null ? null : teamsObj.getJSONObject("away");
        JSONObject penaltyObj = scoreObj == null ? null : scoreObj.getJSONObject("penalty");

        Integer homeGoals = goalsObj == null ? null : goalsObj.getInteger("home");
        Integer awayGoals = goalsObj == null ? null : goalsObj.getInteger("away");
        Integer homePenalty = penaltyObj == null ? null : penaltyObj.getInteger("home");
        Integer awayPenalty = penaltyObj == null ? null : penaltyObj.getInteger("away");

        Map<String, Object> match = new HashMap<String, Object>();
        match.put("date", fixtureObj == null ? "" : fixtureObj.getString("date"));
        match.put("timestamp", fixtureObj == null ? 0 : fixtureObj.getLongValue("timestamp"));
        match.put("status", fixtureObj == null || fixtureObj.getJSONObject("status") == null ? "" : fixtureObj.getJSONObject("status").getString("short"));
        match.put("homeName", homeObj == null ? "" : homeObj.getString("name"));
        match.put("homeLogo", homeObj == null ? "" : homeObj.getString("logo"));
        match.put("awayName", awayObj == null ? "" : awayObj.getString("name"));
        match.put("awayLogo", awayObj == null ? "" : awayObj.getString("logo"));
        match.put("homeGoals", homeGoals);
        match.put("awayGoals", awayGoals);
        match.put("homePenalty", homePenalty);
        match.put("awayPenalty", awayPenalty);
        match.put("scoreText", scoreText(homeGoals, awayGoals, homePenalty, awayPenalty));
        match.put("winnerName", winnerName(homeObj, awayObj, homeGoals, awayGoals, homePenalty, awayPenalty));
        return match;
    }

    private String scoreText(Integer homeGoals, Integer awayGoals, Integer homePenalty, Integer awayPenalty) {
        if (homeGoals == null || awayGoals == null) {
            return "vs";
        }
        String text = homeGoals + " - " + awayGoals;
        if (homePenalty != null && awayPenalty != null) {
            text += " 点球 " + homePenalty + " - " + awayPenalty;
        }
        return text;
    }

    private String winnerName(JSONObject homeObj, JSONObject awayObj, Integer homeGoals, Integer awayGoals,
                              Integer homePenalty, Integer awayPenalty) {
        if (homeGoals == null || awayGoals == null) {
            return "";
        }
        if (homeGoals > awayGoals) {
            return homeObj == null ? "" : homeObj.getString("name");
        }
        if (awayGoals > homeGoals) {
            return awayObj == null ? "" : awayObj.getString("name");
        }
        if (homePenalty != null && awayPenalty != null) {
            if (homePenalty > awayPenalty) {
                return homeObj == null ? "" : homeObj.getString("name");
            }
            if (awayPenalty > homePenalty) {
                return awayObj == null ? "" : awayObj.getString("name");
            }
        }
        return "";
    }

    private void sortMatches(List<Map<String, Object>> matches) {
        Collections.sort(matches, new Comparator<Map<String, Object>>() {
            @Override
            public int compare(Map<String, Object> a, Map<String, Object> b) {
                Long at = Long.valueOf(String.valueOf(a.get("timestamp")));
                Long bt = Long.valueOf(String.valueOf(b.get("timestamp")));
                return at.compareTo(bt);
            }
        });
    }

    private Integer roundWeight(String roundName) {
        if (roundName == null) {
            return 999;
        }
        if (roundName.indexOf("Group Stage - 1") >= 0) {
            return 10;
        }
        if (roundName.indexOf("Group Stage - 2") >= 0) {
            return 20;
        }
        if (roundName.indexOf("Group Stage - 3") >= 0) {
            return 30;
        }
        if (roundName.indexOf("Round of 16") >= 0) {
            return 40;
        }
        if (roundName.indexOf("Quarter") >= 0) {
            return 50;
        }
        if (roundName.indexOf("Semi") >= 0) {
            return 60;
        }
        if (roundName.indexOf("3rd") >= 0 || roundName.indexOf("Third") >= 0) {
            return 70;
        }
        if (roundName.indexOf("Final") >= 0) {
            return 80;
        }
        return 900;
    }

    private String translateRoundName(String roundName) {
        if (roundName == null) {
            return "";
        }
        if (roundName.indexOf("Group Stage - 1") >= 0) {
            return "小组赛第1轮";
        }
        if (roundName.indexOf("Group Stage - 2") >= 0) {
            return "小组赛第2轮";
        }
        if (roundName.indexOf("Group Stage - 3") >= 0) {
            return "小组赛第3轮";
        }
        if (roundName.indexOf("Round of 16") >= 0) {
            return "1/8 决赛";
        }
        if (roundName.indexOf("Quarter") >= 0) {
            return "1/4 决赛";
        }
        if (roundName.indexOf("Semi") >= 0) {
            return "半决赛";
        }
        if (roundName.indexOf("3rd") >= 0 || roundName.indexOf("Third") >= 0) {
            return "三四名决赛";
        }
        if (roundName.indexOf("Final") >= 0) {
            return "决赛";
        }
        return roundName;
    }

    private String requestFootballApi(String requestUrl, String apiKey) throws Exception {
        HttpURLConnection connection = null;
        BufferedReader reader = null;
        try {
            URL url = new URL(requestUrl);
            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setRequestProperty("x-apisports-key", apiKey);

            int status = connection.getResponseCode();
            reader = new BufferedReader(new InputStreamReader(
                    status >= 200 && status < 300 ? connection.getInputStream() : connection.getErrorStream(),
                    "UTF-8"
            ));
            StringBuilder builder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                builder.append(line);
            }
            if (status < 200 || status >= 300) {
                throw new RuntimeException("API HTTP " + status + " " + builder.toString());
            }
            return builder.toString();
        } finally {
            if (reader != null) {
                reader.close();
            }
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private String getConfig(String key) {
        try {
            return ResourceUtil.getConfigByName(key);
        } catch (Exception e) {
            return "";
        }
    }

    private boolean hasApiErrors(JSONObject responseJson) {
        Object errors = responseJson == null ? null : responseJson.get("errors");
        if (errors == null) {
            return false;
        }
        if (errors instanceof JSONObject) {
            return ((JSONObject) errors).size() > 0;
        }
        if (errors instanceof JSONArray) {
            return ((JSONArray) errors).size() > 0;
        }
        return String.valueOf(errors).trim().length() > 0;
    }

    private String apiErrorText(JSONObject responseJson) {
        Object errors = responseJson == null ? null : responseJson.get("errors");
        if (errors == null) {
            return "";
        }
        if (errors instanceof JSONObject) {
            JSONObject errorObj = (JSONObject) errors;
            if (errorObj.size() == 0) {
                return "";
            }
            if (errorObj.getString("plan") != null) {
                return errorObj.getString("plan");
            }
            return errorObj.toJSONString();
        }
        if (errors instanceof JSONArray) {
            JSONArray errorArray = (JSONArray) errors;
            return errorArray.size() == 0 ? "" : errorArray.toJSONString();
        }
        return String.valueOf(errors);
    }
}
