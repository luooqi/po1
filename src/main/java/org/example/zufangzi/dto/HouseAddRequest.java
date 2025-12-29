package org.example.zufangzi.dto;

import org.springframework.web.multipart.MultipartFile;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * 房源添加请求DTO
 */
public class HouseAddRequest {
    
    @NotBlank(message = "房源标题不能为空")
    @Size(max = 100, message = "房源标题不能超过100个字符")
    private String title;
    
    @NotBlank(message = "房源描述不能为空")
    @Size(max = 1000, message = "房源描述不能超过1000个字符")
    private String description;
    
    @NotBlank(message = "房源地址不能为空")
    @Size(max = 200, message = "房源地址不能超过200个字符")
    private String address;
    
    @NotNull(message = "房源价格不能为空")
    @DecimalMin(value = "0.01", message = "房源价格必须大于0")
    private BigDecimal price;
    
    @NotNull(message = "房源面积不能为空")
    @Min(value = 1, message = "房源面积必须大于0")
    private Integer area;
    
    private Integer roomCount;
    private Integer bathrooms;
    private Integer floor;
    private Integer totalFloors;
    
    @DecimalMin(value = "-90.0", message = "纬度范围错误")
    @DecimalMax(value = "90.0", message = "纬度范围错误")
    private Double latitude;
    
    @DecimalMin(value = "-180.0", message = "经度范围错误")
    @DecimalMax(value = "180.0", message = "经度范围错误")
    private Double longitude;
    
    @NotBlank(message = "房源类型不能为空")
    private String type = "RENT";
    
    // 适老化设施
    private Boolean hasElevator = false;
    private Boolean hasHandrail = false;
    private Boolean hasNonSlipFloor = false;
    private Boolean hasEmergencyCall = false;
    private Boolean hasWheelchairAccess = false;
    private Boolean hasGrabBars = false;
    private Boolean hasLowThreshold = false;
    private Boolean hasWideEntrance = false;
    
    // 图片文件
    private MultipartFile[] images;
    
    // Getters and Setters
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
    
    public Integer getBathrooms() {
        return bathrooms;
    }
    
    public void setBathrooms(Integer bathrooms) {
        this.bathrooms = bathrooms;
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
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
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
    
    public MultipartFile[] getImages() {
        return images;
    }
    
    public void setImages(MultipartFile[] images) {
        this.images = images;
    }
}