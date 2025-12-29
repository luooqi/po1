package org.example.zufangzi.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

@Data
@Entity
@Table(name = "houses")
public class House {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;  // 房源标题

    private String description;  // 房源描述

    private String address;  // 地址

    private Double latitude;  // 纬度(百度地图)

    private Double longitude;  // 经度(百度地图)

    private BigDecimal price;  // 价格

    private Integer area;  // 面积(平方米)

    private Integer roomCount;  // 房间数量

    private Integer bathroomCount;  // 浴室数量

    private Integer floor;  // 楼层

    private Integer totalFloors;  // 总楼层

    private String type;  // 类型：RENT(出租), SALE(出售)

    private String status;  // 状态：AVAILABLE(可租售), SOLDED(已成交), REMOVED(已下架)

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "owner_id")
    @JsonManagedReference
    private User seller;  // 卖家

    private String images;  // 图片路径，多个用逗号分隔

    // 适老化设施字段
    private Boolean hasElevator;  // 有无电梯
    private Boolean hasHandrail;  // 扶手安装
    private Boolean hasNonSlipFloor;  // 防滑地板
    private Boolean hasEmergencyCall;  // 紧急呼叫系统
    private Boolean hasWheelchairAccess;  // 轮椅通道
    private Boolean hasGrabBars;  // 抓握扶手
    private Boolean hasLowThreshold;  // 低门槛设计
    private Boolean hasWideEntrance;  // 宽敞入口

    @CreationTimestamp
    private Date createTime;

    @UpdateTimestamp
    private Date updateTime;

    // 手动添加必要的getter和setter方法（Lombok注解处理器问题的临时解决方案）
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public Integer getArea() {
        return area;
    }

    public void setArea(Integer area) {
        this.area = area;
    }

    public Integer getRoomCount() {
        return roomCount;
    }

    public void setRoomCount(Integer roomCount) {
        this.roomCount = roomCount;
    }

    public Integer getBathroomCount() {
        return bathroomCount;
    }

    public void setBathroomCount(Integer bathroomCount) {
        this.bathroomCount = bathroomCount;
    }

    public Integer getFloor() {
        return floor;
    }

    public void setFloor(Integer floor) {
        this.floor = floor;
    }

    public Integer getTotalFloors() {
        return totalFloors;
    }

    public void setTotalFloors(Integer totalFloors) {
        this.totalFloors = totalFloors;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public User getSeller() {
        return seller;
    }

    public void setSeller(User seller) {
        this.seller = seller;
    }

    public String getImages() {
        return images;
    }

    public void setImages(String images) {
        this.images = images;
    }

    public Boolean getHasElevator() {
        return hasElevator;
    }

    public void setHasElevator(Boolean hasElevator) {
        this.hasElevator = hasElevator;
    }

    public Boolean getHasHandrail() {
        return hasHandrail;
    }

    public void setHasHandrail(Boolean hasHandrail) {
        this.hasHandrail = hasHandrail;
    }

    public Boolean getHasNonSlipFloor() {
        return hasNonSlipFloor;
    }

    public void setHasNonSlipFloor(Boolean hasNonSlipFloor) {
        this.hasNonSlipFloor = hasNonSlipFloor;
    }

    public Boolean getHasEmergencyCall() {
        return hasEmergencyCall;
    }

    public void setHasEmergencyCall(Boolean hasEmergencyCall) {
        this.hasEmergencyCall = hasEmergencyCall;
    }

    public Boolean getHasWheelchairAccess() {
        return hasWheelchairAccess;
    }

    public void setHasWheelchairAccess(Boolean hasWheelchairAccess) {
        this.hasWheelchairAccess = hasWheelchairAccess;
    }

    public Boolean getHasGrabBars() {
        return hasGrabBars;
    }

    public void setHasGrabBars(Boolean hasGrabBars) {
        this.hasGrabBars = hasGrabBars;
    }

    public Boolean getHasLowThreshold() {
        return hasLowThreshold;
    }

    public void setHasLowThreshold(Boolean hasLowThreshold) {
        this.hasLowThreshold = hasLowThreshold;
    }

    public Boolean getHasWideEntrance() {
        return hasWideEntrance;
    }

    public void setHasWideEntrance(Boolean hasWideEntrance) {
        this.hasWideEntrance = hasWideEntrance;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public Date getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(Date updateTime) {
        this.updateTime = updateTime;
    }
}

