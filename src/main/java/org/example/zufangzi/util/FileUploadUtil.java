package org.example.zufangzi.util;

import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;

public class FileUploadUtil {

    // 修正：方法参数已声明uploadDir，内部不再重复定义
    public static String saveFile(String uploadDir, String fileName, MultipartFile multipartFile) throws IOException {
        // 检查并创建上传目录（使用方法参数传入的uploadDir，不再重新定义）
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            dir.mkdirs(); // 递归创建目录
        }

        // 创建文件对象（拼接目录和文件名）
        File destFile = new File(dir, fileName); // 使用File(File parent, String child)构造器，更安全
        multipartFile.transferTo(destFile);

        return fileName;
    }

    public static void deleteFile(String uploadDir, String fileName) {
        File file = new File(uploadDir, fileName);
        if (file.exists()) {
            file.delete();
        }
    }
}
