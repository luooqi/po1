package org.example.zufangzi.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.zufangzi.model.House;
import org.example.zufangzi.model.User;
import org.example.zufangzi.repository.HouseRepository;
import org.example.zufangzi.service.HouseService;
import org.example.zufangzi.util.FileUploadUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.UUID;

@Slf4j
@Service
public class HouseServiceImpl implements HouseService {

    // 手动添加log变量（@Slf4j注解处理器问题的临时解决方案）
    private static final Logger log = LoggerFactory.getLogger(HouseServiceImpl.class);

    @Autowired
    private HouseRepository houseRepository;

    @Value("${upload.path}")
    private String uploadPath;

    @Override
    public List<House> findAllAvailableWithSeller() {
        return houseRepository.findAllAvailableWithSeller();
    }

    @Override
    public List<House> findByTypeWithSeller(String type) {
        return houseRepository.findByTypeWithSeller(type);
    }

    @Override
    public List<House> searchHousesWithSeller(String keyword) {
        return houseRepository.searchHousesWithSeller(keyword);
    }

    @Override
    public List<House> findBySellerWithSeller(User seller) {
        return houseRepository.findBySellerWithSeller(seller);
    }

    @Override
    public List<House> findNearbyHousesWithSeller(double lat, double lng, double distance) {
        List<House> allHouses = houseRepository.findNearbyHousesWithSeller(lat, lng, distance);
        return allHouses.stream()
                .filter(house -> calculateDistance(lat, lng, house.getLatitude(), house.getLongitude()) <= distance)
                .collect(Collectors.toList());
    }
    
    // 计算两点间距离（单位：公里）
    private double calculateDistance(double lat1, double lng1, Double lat2, Double lng2) {
        if (lat2 == null || lng2 == null) {
            return Double.MAX_VALUE;
        }
        
        final int R = 6371; // 地球半径（公里）
        double latDistance = Math.toRadians(lat2 - lat1);
        double lngDistance = Math.toRadians(lng2 - lng1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lngDistance / 2) * Math.sin(lngDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    // 保留原有方法以保持兼容性
    @Override
    public List<House> findAllAvailable() {
        return houseRepository.findAllAvailableWithSeller();
    }

    @Override
    public List<House> findByType(String type) {
        return houseRepository.findByTypeWithSeller(type);
    }

    @Override
    public List<House> searchHouses(String keyword) {
        return houseRepository.searchHousesWithSeller(keyword);
    }

    // 管理员：查询与删除
    public List<House> findAllForAdmin() {
        return houseRepository.findAllWithSeller();
    }

    public List<House> searchForAdmin(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return houseRepository.adminSearchAll(keyword.trim());
        }
        return findAllForAdmin();
    }

    public List<House> filterForAdmin(String type, String status) {
        if (type != null && !type.isEmpty()) {
            return houseRepository.adminFindByType(type);
        }
        if (status != null && !status.isEmpty()) {
            return houseRepository.adminFindByStatus(status);
        }
        return findAllForAdmin();
    }

    @Override
    public Optional<House> findById(Long id) {
        return houseRepository.findById(id);
    }

    @Override
    public House findByIdWithSeller(Long id) {
        // 参数验证
        if (id == null || id <= 0) {
            log.warn("查询房源失败：无效的房源ID: {}", id);
            return null;
        }
        
        try {
            log.info("开始查询房源详情，ID: {}", id);
            
            // 首先尝试使用JOIN FETCH查询
            Optional<House> houseOpt = houseRepository.findByIdWithSellerFetch(id);
            if (houseOpt.isPresent()) {
                House house = houseOpt.get();
                log.info("使用JOIN FETCH成功查询到房源，ID: {}, 标题: {}", id, house.getTitle());
                
                // 验证seller是否正确加载
                if (house.getSeller() != null) {
                    log.info("房源seller信息已正确加载，seller ID: {}", house.getSeller().getId());
                    return house;
                }
                
                // 如果seller为null，尝试单独加载seller
                log.warn("房源seller信息为空，尝试单独加载，房源ID: {}", id);
                Optional<User> sellerOpt = houseRepository.findSellerByHouseId(id);
                if (sellerOpt.isPresent()) {
                    house.setSeller(sellerOpt.get());
                    log.info("成功单独加载seller信息，seller ID: {}", house.getSeller().getId());
                } else {
                    log.warn("无法找到房源对应的seller信息，房源ID: {}", id);
                }
                return house;
            }
            
            // 如果JOIN FETCH失败，尝试基本查询
            log.warn("JOIN FETCH查询失败，尝试基本查询，房源ID: {}", id);
            Optional<House> basicHouseOpt = houseRepository.findByIdOnly(id);
            if (basicHouseOpt.isPresent()) {
                House house = basicHouseOpt.get();
                log.info("基本查询成功，房源ID: {}, 标题: {}", id, house.getTitle());
                
                // 单独加载seller信息
                Optional<User> sellerOpt = houseRepository.findSellerByHouseId(id);
                if (sellerOpt.isPresent()) {
                    house.setSeller(sellerOpt.get());
                    log.info("成功单独加载seller信息，seller ID: {}", house.getSeller().getId());
                } else {
                    log.warn("无法找到房源对应的seller信息，房源ID: {}", id);
                }
                return house;
            }
            
            log.warn("未找到房源，ID: {}", id);
            return null;
            
        } catch (Exception e) {
            log.error("查询房源详情时发生异常，ID: {}, 错误: {}", id, e.getMessage(), e);
            return null;
        }
    }

    @Override
    @Transactional
    public House addHouse(House house, MultipartFile[] images) {
        log.info("开始添加房源: {}", house.getTitle());
        
        // 设置房源状态为可用
        house.setStatus("AVAILABLE");
        log.info("设置房源状态为: {}", house.getStatus());
        
        // 处理图片上传
        List<String> imageUrls = new ArrayList<>();
        if (images != null && images.length > 0) {
            log.info("开始处理 {} 张图片", images.length);
            
            // 验证图片数量限制
            if (images.length > 10) {
                throw new RuntimeException("图片数量不能超过10张");
            }
            
            for (MultipartFile file : images) {
                if (!file.isEmpty()) {
                    try {
                        // 验证文件
                        validateImageFile(file);
                        
                        log.info("处理图片文件: {}, 大小: {} bytes", file.getOriginalFilename(), file.getSize());
                        
                        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
                        String uniqueFileName = UUID.randomUUID().toString() + "_" + fileName;
                        // 确保使用绝对路径，并指定houses子目录
                        String absoluteUploadPath = System.getProperty("user.dir") + File.separator + uploadPath + File.separator + "houses";
                        String filePath = FileUploadUtil.saveFile(absoluteUploadPath, uniqueFileName, file);
                        imageUrls.add(uniqueFileName);
                        log.info("图片保存成功: {}", uniqueFileName);
                    } catch (IOException e) {
                        log.error("图片上传失败: {}", e.getMessage(), e);
                        // 清理已上传的文件
                        cleanupUploadedFiles(imageUrls);
                        throw new RuntimeException("图片上传失败: " + e.getMessage());
                    } catch (Exception e) {
                        log.error("图片处理失败: {}", e.getMessage(), e);
                        // 清理已上传的文件
                        cleanupUploadedFiles(imageUrls);
                        throw new RuntimeException("图片处理失败: " + e.getMessage());
                    }
                }
            }
        } else {
            log.info("没有图片需要处理");
        }

        // 保存图片路径（可以用逗号分隔多个图片路径）
        if (!imageUrls.isEmpty()) {
            house.setImages(String.join(",", imageUrls));
            log.info("设置房源图片路径: {}", house.getImages());
        }

        try {
            log.info("准备保存房源到数据库...");
            House savedHouse = houseRepository.save(house);
            log.info("房源保存成功，ID: {}", savedHouse.getId());
            return savedHouse;
        } catch (Exception e) {
            log.error("房源保存失败: {}", e.getMessage(), e);
            // 清理已上传的文件
            cleanupUploadedFiles(imageUrls);
            throw new RuntimeException("房源保存失败: " + e.getMessage());
        }
    }
    
    /**
     * 验证图片文件
     */
    private void validateImageFile(MultipartFile file) {
        // 检查文件大小（限制为5MB）
        long maxSize = 5 * 1024 * 1024; // 5MB
        if (file.getSize() > maxSize) {
            throw new RuntimeException("图片文件大小不能超过5MB");
        }
        
        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("只能上传图片文件");
        }
        
        // 检查文件扩展名
        String fileName = file.getOriginalFilename();
        if (fileName == null || fileName.isEmpty()) {
            throw new RuntimeException("文件名不能为空");
        }
        
        String extension = fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
        if (!List.of("jpg", "jpeg", "png", "gif", "bmp", "webp").contains(extension)) {
            throw new RuntimeException("不支持的图片格式，请上传 JPG、PNG、GIF、BMP 或 WebP 格式的图片");
        }
    }
    
    /**
     * 清理已上传的文件
     */
    private void cleanupUploadedFiles(List<String> fileNames) {
        for (String fileName : fileNames) {
            try {
                String absoluteUploadPath = System.getProperty("user.dir") + File.separator + uploadPath;
                FileUploadUtil.deleteFile(absoluteUploadPath, fileName);
                log.info("清理文件: {}", fileName);
            } catch (Exception e) {
                log.warn("清理文件失败: {}, 错误: {}", fileName, e.getMessage());
            }
        }
    }

    @Override
    @Transactional
    public House updateHouse(Long id, House house, MultipartFile[] images, User currentUser) {
        // 验证房源是否存在
        House existingHouse = houseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("房源不存在"));

        // 验证权限（只有发布者可以修改）
        if (!existingHouse.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("没有权限修改此房源");
        }

        // 更新基本信息
        existingHouse.setTitle(house.getTitle());
        existingHouse.setDescription(house.getDescription());
        existingHouse.setType(house.getType());
        existingHouse.setPrice(house.getPrice());
        existingHouse.setArea(house.getArea());
        existingHouse.setAddress(house.getAddress());
        existingHouse.setLatitude(house.getLatitude());
        existingHouse.setLongitude(house.getLongitude());

        // 如果有新图片上传，处理图片
        if (images != null && images.length > 0) {
            List<String> imageUrls = new ArrayList<>();
            // 保留原图片（如果需要替换可以先删除原图片）
            if (existingHouse.getImages() != null && !existingHouse.getImages().isEmpty()) {
                String[] existingImages = existingHouse.getImages().split(",");
                for (String img : existingImages) {
                    imageUrls.add(img);
                }
            }

            // 添加新图片
            for (MultipartFile file : images) {
                if (!file.isEmpty()) {
                    try {
                        String fileName = StringUtils.cleanPath(file.getOriginalFilename());
                        String uniqueFileName = UUID.randomUUID().toString() + "_" + fileName;
                        // 确保使用绝对路径，并指定houses子目录
                        String absoluteUploadPath = System.getProperty("user.dir") + File.separator + uploadPath + File.separator + "houses";
                        FileUploadUtil.saveFile(absoluteUploadPath, uniqueFileName, file);
                        imageUrls.add(uniqueFileName);
                    } catch (IOException e) {
                        throw new RuntimeException("图片上传失败: " + e.getMessage());
                    }
                }
            }

            existingHouse.setImages(String.join(",", imageUrls));
        }

        return houseRepository.save(existingHouse);
    }

    @Override
    @Transactional
    public void deleteHouse(Long id, User currentUser) {
        House house = houseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("房源不存在"));

        // 验证权限
        if (!house.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("没有权限删除此房源");
        }

        // 删除房源（实际项目中可改为逻辑删除）
        houseRepository.delete(house);

        // 可选：删除关联的图片文件
        if (house.getImages() != null && !house.getImages().isEmpty()) {
            String[] images = house.getImages().split(",");
            for (String image : images) {
                FileUploadUtil.deleteFile(uploadPath, image);
            }
        }
    }

    @Transactional
    public void adminDeleteHouse(Long id) {
        House house = houseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("房源不存在"));
        houseRepository.delete(house);
        if (house.getImages() != null && !house.getImages().isEmpty()) {
            String[] images = house.getImages().split(",");
            for (String image : images) {
                FileUploadUtil.deleteFile(uploadPath, image);
            }
        }
    }

    @Override
    public List<House> findBySeller(User seller) {
        return houseRepository.findBySellerWithSeller(seller);
    }

    @Override
    public List<House> findNearbyHouses(double lat, double lng, double distance) {
        return houseRepository.findNearbyHousesWithSeller(lat, lng, distance);
    }
}

