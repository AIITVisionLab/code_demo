package com.leetcode.config;

import com.leetcode.entity.*;
import com.leetcode.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ProblemRepository problemRepo;
    private final ContestRepository contestRepo;
    private final ContestQuestionRepository questionRepo;

    public DataInitializer(ProblemRepository problemRepo, ContestRepository contestRepo, ContestQuestionRepository questionRepo) {
        this.problemRepo = problemRepo;
        this.contestRepo = contestRepo;
        this.questionRepo = questionRepo;
    }

    @Override
    public void run(String... args) {
        // ===== 编程题 =====
        Problem p1 = new Problem();
        p1.setTitle("A+B Problem");
        p1.setDescription("## 题目描述\n输入两个整数a和b，输出它们的和。\n\n## 输入描述\n一行，两个整数a和b，用空格分隔。\n\n## 输出描述\n一行，一个整数，表示a+b的值。");
        p1.setDifficulty("Easy");
        p1.setTags("基础,模拟");
        p1.setConstraintsText("1 <= a, b <= 1000");
        p1.setLanguageTemplates("{\"python\":\"a, b = map(int, input().split())\\nprint(a + b)\",\"java\":\"import java.util.Scanner;\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner sc = new Scanner(System.in);\\n        int a = sc.nextInt(), b = sc.nextInt();\\n        System.out.println(a + b);\\n    }\\n}\",\"cpp\":\"#include<iostream>\\nusing namespace std;\\nint main(){\\n    int a,b;\\n    cin>>a>>b;\\n    cout<<a+b;\\n    return 0;\\n}\"}");
        p1.setExamples("[{\"input\":\"1 2\",\"output\":\"3\",\"explanation\":\"1+2=3\"},{\"input\":\"10 20\",\"output\":\"30\",\"explanation\":\"10+20=30\"}]");
        p1.setHiddenTestCases("[{\"input\":\"1 2\",\"output\":\"3\"},{\"input\":\"100 200\",\"output\":\"300\"},{\"input\":\"999 1\",\"output\":\"1000\"}]");
        p1.setTimeLimitMs(1000);
        p1.setMemoryLimitKb(262144);
        problemRepo.save(p1);

        Problem p2 = new Problem();
        p2.setTitle("字符串反转");
        p2.setDescription("## 题目描述\n输入一个字符串，输出它的反转结果。\n\n## 输入描述\n一行，一个字符串s，仅包含小写英文字母。\n\n## 输出描述\n一行，反转后的字符串。");
        p2.setDifficulty("Easy");
        p2.setTags("字符串,基础");
        p2.setConstraintsText("1 <= len(s) <= 1000");
        // PLACEHOLDER_P2_REST
        p2.setLanguageTemplates("{\"python\":\"s = input()\\nprint(s[::-1])\",\"java\":\"import java.util.Scanner;\\npublic class Main {\\n    public static void main(String[] args) {\\n        String s = new Scanner(System.in).nextLine();\\n        System.out.println(new StringBuilder(s).reverse());\\n    }\\n}\",\"cpp\":\"#include<iostream>\\n#include<algorithm>\\nusing namespace std;\\nint main(){\\n    string s;\\n    cin>>s;\\n    reverse(s.begin(),s.end());\\n    cout<<s;\\n    return 0;\\n}\"}");
        p2.setExamples("[{\"input\":\"hello\",\"output\":\"olleh\",\"explanation\":\"hello反转为olleh\"},{\"input\":\"abc\",\"output\":\"cba\",\"explanation\":\"abc反转为cba\"}]");
        p2.setHiddenTestCases("[{\"input\":\"hello\",\"output\":\"olleh\"},{\"input\":\"abcdef\",\"output\":\"fedcba\"},{\"input\":\"a\",\"output\":\"a\"}]");
        p2.setTimeLimitMs(1000);
        p2.setMemoryLimitKb(262144);
        problemRepo.save(p2);

        // ===== 竞赛1: 混合题型 =====
        Contest c1 = new Contest();
        c1.setTitle("2026年春季编程能力测评");
        c1.setDescription("本次测评包含单选题、填空题和编程题，请在规定时间内完成所有题目。考试过程中答案会自动保存，请放心作答。");
        c1.setStartTime(LocalDateTime.of(2026, 4, 1, 9, 0));
        c1.setEndTime(LocalDateTime.of(2026, 12, 31, 23, 59));
        c1.setDurationMinutes(120);
        c1.setFullscreenRequired(true);
        c1.setTabSwitchDetection(true);
        c1.setStatus("PUBLISHED");
        contestRepo.save(c1);

        // ===== 竞赛2: 纯选择填空 =====
        Contest c2 = new Contest();
        c2.setTitle("Java基础知识测试");
        c2.setDescription("本测试考察Java基础语法和面向对象编程知识。");
        c2.setStartTime(LocalDateTime.of(2026, 4, 1, 9, 0));
        c2.setEndTime(LocalDateTime.of(2026, 12, 31, 23, 59));
        c2.setDurationMinutes(60);
        c2.setFullscreenRequired(false);
        c2.setTabSwitchDetection(false);
        c2.setStatus("PUBLISHED");
        contestRepo.save(c2);

        // ===== 竞赛3: 草稿 =====
        Contest c3 = new Contest();
        c3.setTitle("算法竞赛模拟赛（未开始）");
        c3.setDescription("即将开始的算法竞赛。");
        c3.setStartTime(LocalDateTime.of(2026, 6, 1, 9, 0));
        c3.setEndTime(LocalDateTime.of(2026, 6, 1, 12, 0));
        c3.setDurationMinutes(180);
        c3.setFullscreenRequired(true);
        c3.setTabSwitchDetection(true);
        c3.setStatus("DRAFT");
        contestRepo.save(c3);

        // ===== 竞赛1题目 =====
        addQ(c1.getId(), "SINGLE_CHOICE", 1, 5, "以下哪个是Java中的基本数据类型？", "[\"String\",\"int\",\"Integer\",\"Object\"]", "B", null);
        addQ(c1.getId(), "SINGLE_CHOICE", 2, 5, "在Python中，以下哪个函数用于获取列表的长度？", "[\"size()\",\"length()\",\"len()\",\"count()\"]", "C", null);
        addQ(c1.getId(), "SINGLE_CHOICE", 3, 5, "HTTP状态码200表示什么？", "[\"服务器错误\",\"未找到资源\",\"请求成功\",\"重定向\"]", "C", null);
        addQ(c1.getId(), "FILL_BLANK", 4, 10, "在C++中，用于动态分配内存的关键字是 ______", null, "new", null);
        addQ(c1.getId(), "FILL_BLANK", 5, 10, "TCP协议建立连接需要经过 ______ 次握手", null, "3", null);
        addQ(c1.getId(), "PROGRAMMING", 6, 30, null, null, null, p1.getId());
        addQ(c1.getId(), "PROGRAMMING", 7, 35, null, null, null, p2.getId());

        // ===== 竞赛2题目 =====
        addQ(c2.getId(), "SINGLE_CHOICE", 1, 10, "Java中哪个关键字用于实现接口？", "[\"extends\",\"implements\",\"interface\",\"abstract\"]", "B", null);
        addQ(c2.getId(), "SINGLE_CHOICE", 2, 10, "Java中String类是否可以被继承？", "[\"可以\",\"不可以\",\"视情况而定\",\"只能在同一个包中继承\"]", "B", null);
        addQ(c2.getId(), "SINGLE_CHOICE", 3, 10, "以下哪个集合类是线程安全的？", "[\"ArrayList\",\"HashMap\",\"Vector\",\"TreeSet\"]", "C", null);
        addQ(c2.getId(), "FILL_BLANK", 4, 10, "Java中所有类的根父类是 ______", null, "Object", null);
        addQ(c2.getId(), "FILL_BLANK", 5, 10, "Java中用于捕获异常的关键字组合是 try 和 ______", null, "catch", null);
    }

    private void addQ(Long contestId, String type, int order, int points, String text, String options, String answer, Long problemId) {
        ContestQuestion q = new ContestQuestion();
        q.setContestId(contestId);
        q.setType(type);
        q.setSortOrder(order);
        q.setPoints(points);
        q.setQuestionText(text);
        q.setOptions(options);
        q.setCorrectAnswer(answer);
        q.setProblemId(problemId);
        questionRepo.save(q);
    }
}
