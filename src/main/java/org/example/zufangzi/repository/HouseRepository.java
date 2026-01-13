package org.example.zufangzi.repository;

import org.example.zufangzi.model.User;
import org.example.zufangzi.model.House;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

    @Repository
    public interface HouseRepository extends JpaRepository<House, Long> {

    // 基本查询方法
    List<House> findByStatus(String status);
    List<House> findByType(String type);
    List<House> findBySeller(User seller);
    
    // 搜索方法
    List<House> findByTitleContaining(String title);
    List<House> findByDescriptionContaining(String description);
    List<House> findByAddressContaining(String address);
    
    // 使用JPQL查询，确保正确加载seller信息
    @Query("SELECT h FROM House h LEFT JOIN FETCH h.seller s WHERE h.status IN ('AVAILABLE', 'SOLDED')")
    List<House> findAllAvailableWithSeller();
    
    @Query("SELECT h FROM House h LEFT JOIN FETCH h.seller s WHERE h.type = :type")
    List<House> findByTypeWithSeller(@Param("type") String type);
    
    @Query("SELECT h FROM House h LEFT JOIN FETCH h.seller s WHERE h.seller = :seller")
    List<House> findBySellerWithSeller(@Param("seller") User seller);
    
    @Query("SELECT h FROM House h LEFT JOIN FETCH h.seller s WHERE h.status IN ('AVAILABLE', 'SOLDED')")
    List<House> findNearbyHousesWithSeller(@Param("lat") double lat, @Param("lng") double lng, @Param("distance") double distance);
    
    // 关键的房源详情查询方法
    @Query("SELECT h FROM House h LEFT JOIN FETCH h.seller s WHERE h.id = :id")
    Optional<House> findByIdWithSellerFetch(@Param("id") Long id);
    
    // 备用查询方法
    @Query("SELECT h FROM House h WHERE h.id = :id")
    Optional<House> findByIdOnly(@Param("id") Long id);
    
    // 单独查询seller信息的方法
    @Query("SELECT h.seller FROM House h WHERE h.id = :id")
    Optional<User> findSellerByHouseId(@Param("id") Long id);
    
    // 搜索方法
    @Query("SELECT DISTINCT h FROM House h LEFT JOIN FETCH h.seller s WHERE " +
           "(LOWER(h.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(h.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(h.address) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "h.status IN ('AVAILABLE', 'SOLDED')")
    List<House> searchHousesWithSellerQuery(@Param("keyword") String keyword);
    
    // 保留原有的方法以保持兼容性
    default List<House> findByTitleContainingOrDescriptionContainingOrAddressContaining(String title, String desc, String address) {
        if (title != null && !title.trim().isEmpty()) {
            return searchHousesWithSellerQuery(title.trim());
        }
        return findAllAvailableWithSeller();
    }
    
    default List<House> searchHouses(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return searchHousesWithSellerQuery(keyword.trim());
        }
        return findAllAvailableWithSeller();
    }
    
    // 添加缺失的searchHousesWithSeller方法
    default List<House> searchHousesWithSeller(String keyword) {
        if (keyword != null && !keyword.trim().isEmpty()) {
            return searchHousesWithSellerQuery(keyword.trim());
        }
        return findAllAvailableWithSeller();
    }
    
    default List<House> findNearbyHouses(double latitude, double longitude, double distance) {
        return findAllAvailableWithSeller();
    }
    
    default List<House> findByStatusWithSeller(String status) {
        if ("AVAILABLE".equals(status)) {
            return findAllAvailableWithSeller();
        }
        return findByStatus(status);
    }

    // 管理员：查询所有房源（包含卖家）
    @Query("SELECT h FROM House h LEFT JOIN FETCH h.seller s")
    List<House> findAllWithSeller();

    // 管理员：关键词搜索（不限制状态）
    @Query("SELECT DISTINCT h FROM House h LEFT JOIN FETCH h.seller s WHERE " +
            "LOWER(h.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.description) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(h.address) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<House> adminSearchAll(@Param("keyword") String keyword);

    // 管理员：按类型过滤（不限制状态）
    @Query("SELECT h FROM House h LEFT JOIN FETCH h.seller s WHERE h.type = :type")
    List<House> adminFindByType(@Param("type") String type);

    // 管理员：按状态过滤
    @Query("SELECT h FROM House h LEFT JOIN FETCH h.seller s WHERE h.status = :status")
    List<House> adminFindByStatus(@Param("status") String status);

    // 管理员：今日新增数量统计
    @Query("SELECT COUNT(h) FROM House h WHERE h.createTime >= :start")
    long countCreatedSince(@Param("start") java.util.Date start);
}
