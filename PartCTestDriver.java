import common.ConsoleLogger;
import protocol.ProtocolHandler;
import dao.CourseDataAccess;
import util.CsvFileHandler;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class PartCTestDriver {
    public static void main(String[] args) {
        try {
            // 创建临时测试CSV文件
            Path tempCsv = Files.createTempFile("test_data", ".csv");
            String csvPath = tempCsv.toString();
            
            // 写入测试数据
            try (FileWriter writer = new FileWriter(csvPath)) {
                writer.write("code,title,instructor,semester,time,classroom,deleted\n");
                writer.write("COMP3003,Data Networks,Smith,2025S,Mon 10:00,R101,false\n");
                writer.write("COMP3004,Operating Systems,Lee,2025S,Tue 14:00,R202,false\n");
                writer.write("COMP3005,Software Engineering,Chen,2025F,Wed 09:00,R303,false\n");
            }
            
            // 初始化组件
            CsvFileHandler csvHandler = new CsvFileHandler(csvPath);
            CourseDataAccess dataAccess = new CourseDataAccess(csvHandler);
            ConsoleLogger logger = new ConsoleLogger();
            ProtocolHandler handler = new ProtocolHandler(dataAccess, logger);
            
            String ip = "127.0.0.1";
            
            System.out.println("=== Part C Protocol Handler Test ===");
            System.out.println("Using temporary CSV: " + csvPath);
            System.out.println();
            
            // 测试1: 登录
            run(handler, ip, "LOGIN admin admin123");
            
            // 测试2: 查询课程
            run(handler, ip, "QUERY CODE COMP3003");
            
            // 测试3: 错误格式的更新
            run(handler, ip, "UPDATE COMP3003 TIME");
            
            // 测试4: 正确更新课程时间
            run(handler, ip, "UPDATE COMP3003 TIME=Fri 16:00");
            
            // 测试5: 验证更新
            run(handler, ip, "QUERY CODE COMP3003");
            
            // 测试6: 添加新课程
            run(handler, ip, "ADD code=COMP3999 title=Capstone instructor=Taylor semester=2025F time=Thu 13:00 classroom=R404");
            
            // 测试7: 查询新增课程
            run(handler, ip, "QUERY INSTRUCTOR Taylor");
            
            // 测试8: 查询不存在的课程
            run(handler, ip, "QUERY CODE NONEXISTENT");
            
            // 测试9: 无效格式查询
            run(handler, ip, "INVALID COMMAND");
            
            // 清理临时文件
            Files.deleteIfExists(tempCsv);
            
        } catch (IOException e) {
            System.err.println("Failed to create temp file: " + e.getMessage());
        }
    }

    private static void run(ProtocolHandler handler, String ip, String request) {
        System.out.println("> " + request);
        String response = handler.handleInput(request, ip);
        System.out.println("< " + response);
        System.out.println("---");
    }
}