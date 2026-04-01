package com.leetcode;

import com.leetcode.entity.Problem;
import com.leetcode.repository.ProblemRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@SpringBootApplication
public class LeetcodeBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(LeetcodeBackendApplication.class, args);
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**").allowedOrigins("*").allowedMethods("*");
            }
        };
    }

    @Bean
    public CommandLineRunner initProblems(ProblemRepository problemRepository) {
        return args -> {
            if (problemRepository.count() > 0) {
                return;
            }

            Problem p1 = new Problem();
            p1.setTitle("两数之和");
            p1.setDescription("""
                    给定一个整数数组 nums 和一个整数 target，请你在数组中找出和为目标值 target 的那两个整数，并返回它们的下标。

                    输入描述:
                    第一行输入数组长度 n。
                    第二行输入 n 个整数。
                    第三行输入目标值 target。

                    输出描述:
                    输出两个下标（从 0 开始），以空格分隔。
                    若不存在，输出 -1 -1。
                    """);
            p1.setDifficulty("Easy");
            p1.setTags("数组,哈希表");
            p1.setConstraintsText("2 <= n <= 10^5, -10^9 <= nums[i], target <= 10^9");
            p1.setTemplateCode("import sys\n\n# TODO\n");
            p1.setLanguageTemplates("""
                    {
                      "java": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner scanner = new Scanner(System.in);\\n    }\\n}\\n",
                      "cpp": "#include <bits/stdc++.h>\\nusing namespace std;\\n\\nint main() {\\n    ios::sync_with_stdio(false);\\n    cin.tie(nullptr);\\n    return 0;\\n}\\n",
                      "python": "import sys\\n\\n# TODO\\n"
                    }
                    """);
            p1.setExamples("[{\"input\":\"4\\n2 7 11 15\\n9\",\"output\":\"0 1\",\"explanation\":\"因为 nums[0] + nums[1] == 9\"}]");
            p1.setHiddenTestCases("[{\"input\":\"3\\n3 2 4\\n6\",\"output\":\"1 2\"}]");
            p1.setTimeLimitMs(1000);
            p1.setMemoryLimitKb(262144);

            Problem p2 = new Problem();
            p2.setTitle("有效括号");
            p2.setDescription("""
                    给定一个只包含 '(', ')', '{', '}', '[' ,']' 的字符串，判断字符串是否有效。

                    输入描述:
                    输入一行字符串 s。

                    输出描述:
                    若有效输出 true，否则输出 false。
                    """);
            p2.setDifficulty("Medium");
            p2.setTags("栈,字符串");
            p2.setConstraintsText("1 <= s.length <= 10^5");
            p2.setTemplateCode("import sys\n\n# TODO\n");
            p2.setLanguageTemplates("""
                    {
                      "java": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner scanner = new Scanner(System.in);\\n    }\\n}\\n",
                      "cpp": "#include <bits/stdc++.h>\\nusing namespace std;\\n\\nint main() {\\n    ios::sync_with_stdio(false);\\n    cin.tie(nullptr);\\n    return 0;\\n}\\n",
                      "python": "import sys\\n\\n# TODO\\n"
                    }
                    """);
            p2.setExamples("[{\"input\":\"()[]{}\",\"output\":\"true\"},{\"input\":\"(]\",\"output\":\"false\"}]");
            p2.setHiddenTestCases("[{\"input\":\"([{}])\",\"output\":\"true\"}]");
            p2.setTimeLimitMs(1000);
            p2.setMemoryLimitKb(262144);

            Problem p3 = new Problem();
            p3.setTitle("二叉树层序遍历");
            p3.setDescription("""
                    给你一棵二叉树的根节点 root，返回其节点值的层序遍历结果。

                    输入描述:
                    使用数组形式表示二叉树（空节点为 null）。

                    输出描述:
                    按层输出，每层一行或使用二维数组格式均可。
                    """);
            p3.setDifficulty("Hard");
            p3.setTags("二叉树,广度优先搜索");
            p3.setConstraintsText("树中节点数目在 [0, 2000] 范围内");
            p3.setTemplateCode("import sys\n\n# TODO\n");
            p3.setLanguageTemplates("""
                    {
                      "java": "import java.util.*;\\n\\npublic class Main {\\n    public static void main(String[] args) {\\n        Scanner scanner = new Scanner(System.in);\\n    }\\n}\\n",
                      "cpp": "#include <bits/stdc++.h>\\nusing namespace std;\\n\\nint main() {\\n    ios::sync_with_stdio(false);\\n    cin.tie(nullptr);\\n    return 0;\\n}\\n",
                      "python": "import sys\\n\\n# TODO\\n"
                    }
                    """);
            p3.setExamples("[{\"input\":\"[3,9,20,null,null,15,7]\",\"output\":\"[[3],[9,20],[15,7]]\"}]");
            p3.setHiddenTestCases("[{\"input\":\"[]\",\"output\":\"[]\"}]");
            p3.setTimeLimitMs(1500);
            p3.setMemoryLimitKb(262144);

            problemRepository.save(p1);
            problemRepository.save(p2);
            problemRepository.save(p3);
        };
    }
}
