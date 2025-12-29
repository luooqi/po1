package org.example.zufangzi.service;

import org.example.zufangzi.model.House;
import org.example.zufangzi.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

public interface HouseService {
    // 获取所有可用房源，同时加载seller信息
    List<House> findAllAvailableWithSeller();

    // 根据类型获取房源，同时加载seller信息
    List<House> findByTypeWithSeller(String type);

    // 搜索房源，同时加载seller信息
    List<House> searchHousesWithSeller(String keyword);

    // 根据ID获取房源，同时加载seller信息
    House findByIdWithSeller(Long id);

    // 获取用户发布的房源，同时加载seller信息
    List<House> findBySellerWithSeller(User seller);

    // 查找附近的房源，同时加载seller信息
    List<House> findNearbyHousesWithSeller(double lat, double lng, double distance);

    // 保留原有方法以保持兼容性
    List<House> findAllAvailable();
    List<House> findByType(String type);
    List<House> searchHouses(String keyword);
    Optional<House> findById(Long id);
    List<House> findBySeller(User seller);
    List<House> findNearbyHouses(double lat, double lng, double distance);

    // 添加新房源
    House addHouse(House house, MultipartFile[] images);

    // 更新房源信息
    House updateHouse(Long id, House house, MultipartFile[] images, User currentUser);

    // 删除房源
    void deleteHouse(Long id, User currentUser);

    // 管理员功能
    List<House> findAllForAdmin();
    List<House> searchForAdmin(String keyword);
    List<House> filterForAdmin(String type, String status);
    void adminDeleteHouse(Long id);
}
