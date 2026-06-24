import dao.CourseDataAccess;
import util.CsvFileHandler;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public class PartBTestDriver {
    public static void main(String[] args) {
        System.out.println("=".repeat(60));
        System.out.println("  Part B — Data Persistence Layer Test Driver");
        System.out.println("=".repeat(60));

        try {
            // 创建临时测试CSV文件
            Path tempCsv = Files.createTempFile("data_test", ".csv");
            String csvPath = tempCsv.toString();
            
            // 初始化CSV处理和数据访问层
            CsvFileHandler csvHandler = new CsvFileHandler(csvPath);
            CourseDataAccess dao = new CourseDataAccess(csvHandler);
            
            // 1. 初始化样本数据
            System.out.println("\n--- 1. Initialize sample data ---");
            boolean result1 = dao.update("COMP3003", map("title", "Data Networks", "instructor", "Smith", 
                "semester", "2025S", "time", "Mon 10:00", "classroom", "R101"));
            System.out.println("Add COMP3003: " + (result1 ? "SUCCESS" : "FAILED"));
            
            boolean result2 = dao.update("COMP3004", map("title", "Operating Systems", "instructor", "Lee", 
                "semester", "2025S", "time", "Tue 14:00", "classroom", "R202"));
            System.out.println("Add COMP3004: " + (result2 ? "SUCCESS" : "FAILED"));
            
            boolean result3 = dao.update("COMP3005", map("title", "Software Engineering", "instructor", "Chen", 
                "semester", "2025F", "time", "Wed 09:00", "classroom", "R303"));
            System.out.println("Add COMP3005: " + (result3 ? "SUCCESS" : "FAILED"));

            // 2. 测试查询功能
            System.out.println("\n--- 2. Test query functionality ---");
            
            // 按代码查询
            String queryResult = dao.query("CODE COMP3003");
            System.out.println("Query CODE COMP3003: " + queryResult);
            assertTrue("Query CODE COMP3003 contains Data Networks", queryResult.contains("Data Networks"));
            
            // 按讲师查询
            queryResult = dao.query("INSTRUCTOR Smith");
            System.out.println("Query INSTRUCTOR Smith: " + queryResult);
            assertTrue("Query INSTRUCTOR Smith found", queryResult.contains("COMP3003"));
            
            // 按教室查询
            queryResult = dao.query("CLASSROOM R101");
            System.out.println("Query CLASSROOM R101: " + queryResult);
            assertTrue("Query CLASSROOM R101 found", queryResult.contains("COMP3003"));
            
            // 按学期查询
            queryResult = dao.query("SEMESTER 2025S");
            System.out.println("Query SEMESTER 2025S: " + queryResult);
            assertTrue("Query SEMESTER 2025S contains COMP3003", queryResult.contains("COMP3003"));
            assertTrue("Query SEMESTER 2025S contains COMP3004", queryResult.contains("COMP3004"));
            
            // 查询不存在的课程
            queryResult = dao.query("CODE NONEXIST");
            System.out.println("Query CODE NONEXIST: " + queryResult);
            assertTrue("Query NONEXIST returns error", queryResult.contains("ERROR"));

            // 3. 测试更新功能
            System.out.println("\n--- 3. Test update functionality ---");
            
            // 更新课程时间
            boolean updateResult = dao.update("COMP3003", map("time", "Mon 14:00"));
            System.out.println("Update COMP3003 time: " + (updateResult ? "SUCCESS" : "FAILED"));
            assertTrue("Update COMP3003 time successful", updateResult);
            
            // 验证更新
            queryResult = dao.query("CODE COMP3003");
            System.out.println("After update, COMP3003: " + queryResult);
            assertTrue("Updated time appears in query", queryResult.contains("Mon 14:00"));

            // 4. 测试冲突检测
            System.out.println("\n--- 4. Test Conflict Detection ---");
            
            // 尝试添加冲突课程（相同时间、相同教室）
            boolean conflictResult = dao.update("COMP3099", map("title", "Conflict Course", "instructor", "Test", 
                "semester", "2025S", "time", "Mon 14:00", "classroom", "R101"));
            System.out.println("Add conflicting course (Mon 14:00 R101): " + 
                (conflictResult ? "ADDED (BAD!)" : "REJECTED (GOOD)"));
            assertFalse("ConflictDetector should reject conflicting course", conflictResult);
            
            // 添加不冲突课程（不同教室）
            boolean noConflictResult = dao.update("COMP3099", map("title", "Safe Course", "instructor", "Test", 
                "semester", "2025S", "time", "Mon 14:00", "classroom", "R999"));
            System.out.println("Add non-conflicting course (Mon 14:00 R999): " + 
                (noConflictResult ? "ADDED (GOOD)" : "REJECTED (BAD!)"));
            assertTrue("Non-conflicting course should be added", noConflictResult);

            // 5. 测试删除功能
            System.out.println("\n--- 5. Test DELETE functionality ---");
            
            // 软删除课程
            boolean deleteResult = dao.update("COMP3004", map("deleted", "true"));
            System.out.println("Delete COMP3004: " + (deleteResult ? "SUCCESS" : "FAILED"));
            assertTrue("Delete COMP3004 successful", deleteResult);
            
            // 验证删除
            queryResult = dao.query("CODE COMP3004");
            System.out.println("After delete, COMP3004: " + queryResult);
            assertTrue("Deleted course should not appear in query", queryResult.contains("ERROR"));

            // 6. 测试CSV持久化
            System.out.println("\n--- 6. Test CSV Persistence ---");
            
            // 重新加载数据
            dao.reload();
            
            // 验证数据仍然存在
            queryResult = dao.query("CODE COMP3003");
            System.out.println("After reload, COMP3003: " + (queryResult.contains("ERROR") ? "NOT FOUND" : "FOUND"));
            assertTrue("COMP3003 persists after reload", !queryResult.contains("ERROR"));
            
            // 验证删除的课程仍然被标记为删除
            queryResult = dao.query("CODE COMP3004");
            System.out.println("After reload, COMP3004: " + queryResult);
            assertTrue("Deleted COMP3004 remains deleted after reload", queryResult.contains("ERROR"));

            // 清理临时文件
            Files.deleteIfExists(tempCsv);
            
            System.out.println("\n" + "=".repeat(60));
            System.out.println("  All Part B tests completed successfully!");
            System.out.println("=".repeat(60));
            
        } catch (IOException e) {
            System.err.println("File operation failed: " + e.getMessage());
            System.exit(1);
        }
    }

    // ========== 断言辅助方法 ==========

    private static void assertTrue(String label, boolean condition) {
        if (!condition) {
            System.err.println("  [FAIL] " + label);
            System.exit(1);
        } else {
            System.out.println("  [PASS] " + label);
        }
    }

    private static void assertFalse(String label, boolean condition) {
        assertTrue(label, !condition);
    }

    private static Map<String, String> map(String... kv) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return m;
    }
}