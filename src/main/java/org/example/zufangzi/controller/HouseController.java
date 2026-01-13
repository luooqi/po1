package org.example.zufangzi.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.zufangzi.dto.HouseAddRequest;
import org.example.zufangzi.model.House;
import org.example.zufangzi.model.User;
import org.example.zufangzi.model.Favorite;
import org.example.zufangzi.service.HouseService;
import org.example.zufangzi.service.UserService;
import org.example.zufangzi.repository.FavoriteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequestMapping("/houses")
public class HouseController {
    
    // 手动添加log变量（@Slf4j注解处理器问题的临时解决方案）
    private static final Logger log = LoggerFactory.getLogger(HouseController.class);

    @Autowired
    private HouseService houseService;

    @Autowired
    private UserService userService;
    
    @Autowired
    private FavoriteRepository favoriteRepository;

    @Value("${baidu.map.ak}")
    private String baiduMapAk;

    // 房源列表
    @GetMapping
    public String listHouses(@RequestParam(required = false) String type,
                             @RequestParam(required = false) String keyword,
                             Model model) {
        List<House> houses;

        try {
            if (keyword != null && !keyword.isEmpty()) {
                houses = houseService.searchHousesWithSeller(keyword);
                model.addAttribute("keyword", keyword);
                log.info("搜索房源，关键词: {}, 结果数量: {}", keyword, houses.size());
            } else if (type != null && !type.isEmpty()) {
                houses = houseService.findByTypeWithSeller(type);
                model.addAttribute("type", type);
                log.info("按类型查询房源，类型: {}, 结果数量: {}", type, houses.size());
            } else {
                houses = houseService.findAllAvailableWithSeller();
                log.info("查询所有可用房源，结果数量: {}", houses.size());
            }

            model.addAttribute("houses", houses);
            model.addAttribute("baiduMapAk", baiduMapAk);
            return "houses/list";
        } catch (Exception e) {
            log.error("获取房源列表失败: {}", e.getMessage(), e);
            model.addAttribute("error", "获取房源列表失败，请稍后重试");
            model.addAttribute("houses", new ArrayList<>());
            model.addAttribute("baiduMapAk", baiduMapAk);
            return "houses/list";
        }
    }

    // 地图选房页面
    @GetMapping("/map")
    public String mapPage(Model model) {
        model.addAttribute("baiduMapAk", baiduMapAk);
        return "houses/map-select";
    }

    // 地图选房页面 - 兼容路径
    @GetMapping("/map-select")
    public String mapSelectPage(Model model) {
        model.addAttribute("baiduMapAk", baiduMapAk);
        return "houses/map-select";
    }

    // API端点：获取房源列表（JSON格式）
    @GetMapping("/list/api")
    @ResponseBody
    public List<House> getHousesApi(@RequestParam(required = false) String type,
                                    @RequestParam(required = false) String keyword,
                                    @RequestParam(required = false) Boolean hasElevator,
                                    @RequestParam(required = false) Boolean hasHandrail,
                                    @RequestParam(required = false) Boolean hasNonSlipFloor,
                                    @RequestParam(required = false) Boolean hasEmergencyCall,
                                    @RequestParam(required = false) Boolean hasWheelchairAccess,
                                    @RequestParam(required = false) Boolean hasGrabBars,
                                    @RequestParam(required = false) Boolean hasLowThreshold,
                                    @RequestParam(required = false) Boolean hasWideEntrance) {
        List<House> houses;

        try {
            if (keyword != null && !keyword.isEmpty()) {
                houses = houseService.searchHousesWithSeller(keyword);
            } else if (type != null && !type.isEmpty()) {
                houses = houseService.findByTypeWithSeller(type);
            } else {
                houses = houseService.findAllAvailableWithSeller();
            }
        } catch (Exception e) {
            log.error("获取房源API数据失败: {}", e.getMessage(), e);
            return new ArrayList<>();
        }

        // 应用适老化设施筛选
        if (hasElevator != null || hasHandrail != null || hasNonSlipFloor != null || 
            hasEmergencyCall != null || hasWheelchairAccess != null || hasGrabBars != null ||
            hasLowThreshold != null || hasWideEntrance != null) {
            
            houses = houses.stream().filter(house -> {
                boolean matches = true;
                
                if (hasElevator != null && hasElevator) {
                    matches = matches && Boolean.TRUE.equals(house.getHasElevator());
                }
                if (hasHandrail != null && hasHandrail) {
                    matches = matches && Boolean.TRUE.equals(house.getHasHandrail());
                }
                if (hasNonSlipFloor != null && hasNonSlipFloor) {
                    matches = matches && Boolean.TRUE.equals(house.getHasNonSlipFloor());
                }
                if (hasEmergencyCall != null && hasEmergencyCall) {
                    matches = matches && Boolean.TRUE.equals(house.getHasEmergencyCall());
                }
                if (hasWheelchairAccess != null && hasWheelchairAccess) {
                    matches = matches && Boolean.TRUE.equals(house.getHasWheelchairAccess());
                }
                if (hasGrabBars != null && hasGrabBars) {
                    matches = matches && Boolean.TRUE.equals(house.getHasGrabBars());
                }
                if (hasLowThreshold != null && hasLowThreshold) {
                    matches = matches && Boolean.TRUE.equals(house.getHasLowThreshold());
                }
                if (hasWideEntrance != null && hasWideEntrance) {
                    matches = matches && Boolean.TRUE.equals(house.getHasWideEntrance());
                }
                
                return matches;
            }).collect(java.util.stream.Collectors.toList());
        }

        return houses;
    }

    // 加载地图上的房源
    @GetMapping("/map-data")
    @ResponseBody
    public List<House> getHousesForMap(@RequestParam double lat,
                                       @RequestParam double lng,
                                       @RequestParam(defaultValue = "5") double distance) {
        try {
            return houseService.findNearbyHousesWithSeller(lat, lng, distance);
        } catch (Exception e) {
            log.error("获取地图房源数据失败: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    // 地图搜索接口 - 支持按地址关键词搜索房源
    @GetMapping("/map-search")
    @ResponseBody
    public List<House> searchHousesForMap(@RequestParam String keyword,
                                          @RequestParam(required = false) Double lat,
                                          @RequestParam(required = false) Double lng,
                                          @RequestParam(defaultValue = "10") Double distance) {
        try {
            // 首先按关键词搜索房源
            List<House> searchResults = houseService.searchHousesWithSeller(keyword);
            
            // 如果提供了坐标，进一步筛选附近的房源
            if (lat != null && lng != null && !searchResults.isEmpty()) {
                List<House> nearbyResults = new ArrayList<>();
                for (House house : searchResults) {
                    if (house.getLatitude() != null && house.getLongitude() != null) {
                        double distanceBetween = calculateDistance(lat, lng, 
                                house.getLatitude(), house.getLongitude());
                        if (distanceBetween <= distance) {
                            nearbyResults.add(house);
                        }
                    }
                }
                return nearbyResults;
            }
            
            return searchResults;
        } catch (Exception e) {
            log.error("地图搜索房源失败: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    // 计算两点间距离的辅助方法
    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // 地球半径（公里）
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    // 房源详情
    @GetMapping("/{id}")
    public String houseDetail(@PathVariable Long id, Model model, Authentication auth) {
        log.info("开始获取房源详情，ID: {}", id);
        
        try {
            // 参数验证
            if (id == null || id <= 0) {
                log.warn("无效的房源ID: {}", id);
                model.addAttribute("error", "无效的房源ID");
                model.addAttribute("errorCode", "INVALID_ID");
                return "error";
            }

            // 获取房源信息
            House house = null;
            try {
                house = houseService.findByIdWithSeller(id);
                log.info("房源查询结果: {}", house != null ? "找到房源" : "未找到房源");
            } catch (Exception e) {
                log.error("查询房源时发生异常，ID: {}, 异常: {}", id, e.getMessage(), e);
                model.addAttribute("error", "查询房源信息时发生错误");
                model.addAttribute("errorCode", "DATABASE_ERROR");
                return "error";
            }

            if (house == null) {
                log.warn("房源不存在，ID: {}", id);
                model.addAttribute("error", "抱歉，您访问的房源不存在或已下架");
                model.addAttribute("errorCode", "HOUSE_NOT_FOUND");
                return "error";
            }

            // 验证房源数据完整性
            if (house.getTitle() == null || house.getTitle().trim().isEmpty()) {
                log.warn("房源数据不完整，缺少标题，ID: {}", id);
                house.setTitle("房源标题暂缺");
            }
            
            if (house.getDescription() == null) {
                house.setDescription("暂无描述");
            }
            
            if (house.getAddress() == null || house.getAddress().trim().isEmpty()) {
                house.setAddress("地址信息暂缺");
            }

            // 安全地处理卖家信息
            User seller = house.getSeller();
            if (seller == null) {
                log.warn("房源缺少卖家信息，ID: {}", id);
                // 创建一个默认的卖家对象避免模板错误
                seller = new User();
                seller.setId(0L);
                seller.setName("未知房东");
                seller.setPhone("未提供");
                house.setSeller(seller);
            } else {
                // 确保卖家信息完整
                if (seller.getName() == null || seller.getName().trim().isEmpty()) {
                    seller.setName("房东");
                }
                if (seller.getPhone() == null || seller.getPhone().trim().isEmpty()) {
                    seller.setPhone("未提供");
                }
                log.info("房源卖家信息: ID={}, 姓名={}", seller.getId(), seller.getName());
            }

            // 设置模型属性
            model.addAttribute("house", house);
            model.addAttribute("baiduMapAk", baiduMapAk);

            // 检查当前用户是否是卖家
            boolean isOwner = false;
            boolean isFavorited = false;
            if (auth != null && auth.isAuthenticated()) {
                try {
                    String username = auth.getName();
                    User currentUser = userService.findByUsername(username).orElse(null);
                    if (currentUser != null && house.getSeller() != null) {
                        isOwner = house.getSeller().getId().equals(currentUser.getId());
                    }
                    log.info("用户权限检查: 用户={}, 是否为房东={}", username, isOwner);
                    if (currentUser != null) {
                        try {
                            isFavorited = favoriteRepository.existsByUserAndHouse(currentUser, house);
                        } catch (Exception e) {
                            log.warn("检查收藏状态异常: {}", e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    log.warn("检查用户权限时发生异常: {}", e.getMessage());
                }
            }
            model.addAttribute("isOwner", isOwner);
            model.addAttribute("isFavorited", isFavorited);

            log.info("房源详情页面数据准备完成，ID: {}", id);
            return "houses/detail";
            
        } catch (Exception e) {
            log.error("获取房源详情时发生未预期的异常，ID: {}, 异常类型: {}, 异常信息: {}", 
                     id, e.getClass().getSimpleName(), e.getMessage(), e);
            model.addAttribute("error", "系统繁忙，请稍后重试");
            model.addAttribute("errorCode", "SYSTEM_ERROR");
            return "error";
        }
    }

    // 添加房源页面
    @GetMapping("/add")
    public String addHousePage(Model model) {
        model.addAttribute("house", new House());
        model.addAttribute("baiduMapAk", baiduMapAk);
        return "houses/add";
    }

    // 处理添加房源
    @PostMapping("/add-test")
    public String addHouseTest(@RequestParam("title") String title,
                              @RequestParam("description") String description,
                              @RequestParam("address") String address,
                              @RequestParam("price") String price,
                              @RequestParam("area") String area,
                              @RequestParam(value = "type", defaultValue = "RENT") String type,
                              Authentication auth) {
        log.error("=== 简化测试方法被调用 ===");
        log.info("房源标题: {}", title);
        log.info("房源描述: {}", description);
        log.info("房源地址: {}", address);
        log.info("价格: {}", price);
        log.info("面积: {}", area);
        log.info("类型: {}", type);
        log.info("用户: {}", auth != null ? auth.getName() : "null");
        
        return "redirect:/houses";
    }

    @PostMapping("/add-test2")
    public String addHouseTest2(@RequestParam("title") String title,
                               @RequestParam("description") String description,
                               @RequestParam("address") String address,
                               @RequestParam("price") String price,
                               @RequestParam("area") String area,
                               @RequestParam(value = "rooms", required = false) String rooms,
                               @RequestParam(value = "bathrooms", required = false) String bathrooms,
                               @RequestParam(value = "floor", required = false) String floor,
                               @RequestParam(value = "totalFloors", required = false) String totalFloors,
                               @RequestParam(value = "latitude", required = false) String latitude,
                               @RequestParam(value = "longitude", required = false) String longitude,
                               @RequestParam(value = "type", defaultValue = "RENT") String type,
                               @RequestParam(value = "hasElevator", required = false) Boolean hasElevator,
                               @RequestParam(value = "hasHandrail", required = false) Boolean hasHandrail,
                               @RequestParam(value = "hasNonSlipFloor", required = false) Boolean hasNonSlipFloor,
                               @RequestParam(value = "hasEmergencyCall", required = false) Boolean hasEmergencyCall,
                               @RequestParam(value = "hasWheelchairAccess", required = false) Boolean hasWheelchairAccess,
                               @RequestParam(value = "hasGrabBars", required = false) Boolean hasGrabBars,
                               @RequestParam(value = "hasLowThreshold", required = false) Boolean hasLowThreshold,
                               @RequestParam(value = "hasWideEntrance", required = false) Boolean hasWideEntrance,
                               Authentication auth) {
        log.error("=== 完整参数测试方法被调用（无文件上传） ===");
        log.info("房源标题: {}", title);
        log.info("房源描述: {}", description);
        log.info("房源地址: {}", address);
        log.info("价格: {}", price);
        log.info("面积: {}", area);
        log.info("类型: {}", type);
        log.info("用户: {}", auth != null ? auth.getName() : "null");
        
        return "redirect:/houses";
    }

    @PostMapping("/add-test3")
    public String addHouseTest3(@RequestParam("title") String title,
                               @RequestParam("description") String description,
                               @RequestParam("address") String address,
                               @RequestParam("price") String price,
                               @RequestParam("area") String area,
                               @RequestParam(value = "rooms", required = false) String rooms,
                               @RequestParam(value = "bathrooms", required = false) String bathrooms,
                               @RequestParam(value = "floor", required = false) String floor,
                               @RequestParam(value = "totalFloors", required = false) String totalFloors,
                               @RequestParam(value = "latitude", required = false) String latitude,
                               @RequestParam(value = "longitude", required = false) String longitude,
                               @RequestParam(value = "type", defaultValue = "RENT") String type,
                               @RequestParam(value = "hasElevator", required = false) Boolean hasElevator,
                               @RequestParam(value = "hasHandrail", required = false) Boolean hasHandrail,
                               @RequestParam(value = "hasNonSlipFloor", required = false) Boolean hasNonSlipFloor,
                               @RequestParam(value = "hasEmergencyCall", required = false) Boolean hasEmergencyCall,
                               @RequestParam(value = "hasWheelchairAccess", required = false) Boolean hasWheelchairAccess,
                               @RequestParam(value = "hasGrabBars", required = false) Boolean hasGrabBars,
                               @RequestParam(value = "hasLowThreshold", required = false) Boolean hasLowThreshold,
                               @RequestParam(value = "hasWideEntrance", required = false) Boolean hasWideEntrance,
                               Authentication auth) {
        log.error("=== 不含文件上传的完整测试方法被调用 ===");
        log.info("房源标题: {}", title);
        log.info("房源描述: {}", description);
        log.info("房源地址: {}", address);
        log.info("价格: {}", price);
        log.info("面积: {}", area);
        log.info("类型: {}", type);
        log.info("用户: {}", auth != null ? auth.getName() : "null");
        
        try {
            // 参数验证
            if (title == null || title.trim().isEmpty()) {
                throw new RuntimeException("房源标题不能为空");
            }
            if (description == null || description.trim().isEmpty()) {
                throw new RuntimeException("房源描述不能为空");
            }
            if (address == null || address.trim().isEmpty()) {
                throw new RuntimeException("房源地址不能为空");
            }
            if (price == null || price.trim().isEmpty()) {
                throw new RuntimeException("房源价格不能为空");
            }
            if (area == null || area.trim().isEmpty()) {
                throw new RuntimeException("房源面积不能为空");
            }
            
            // 手动创建House对象
            House house = new House();
            house.setTitle(title.trim());
            house.setDescription(description.trim());
            house.setAddress(address.trim());
            house.setType(type);
            
            // 转换数值类型
            try {
                house.setPrice(new java.math.BigDecimal(price.trim()));
                house.setArea(Integer.parseInt(area.trim()));
                
                if (rooms != null && !rooms.trim().isEmpty()) {
                    house.setRoomCount(Integer.parseInt(rooms.trim()));
                }
                if (latitude != null && !latitude.trim().isEmpty()) {
                    house.setLatitude(Double.parseDouble(latitude.trim()));
                }
                if (longitude != null && !longitude.trim().isEmpty()) {
                    house.setLongitude(Double.parseDouble(longitude.trim()));
                }
            } catch (NumberFormatException e) {
                log.error("数值转换错误: {}", e.getMessage());
                throw new RuntimeException("输入的数值格式不正确: " + e.getMessage());
            }
            
            // 设置适老化设施（确保不为null）
            house.setHasElevator(hasElevator != null ? hasElevator : false);
            house.setHasHandrail(hasHandrail != null ? hasHandrail : false);
            house.setHasNonSlipFloor(hasNonSlipFloor != null ? hasNonSlipFloor : false);
            house.setHasEmergencyCall(hasEmergencyCall != null ? hasEmergencyCall : false);
            house.setHasWheelchairAccess(hasWheelchairAccess != null ? hasWheelchairAccess : false);
            house.setHasGrabBars(hasGrabBars != null ? hasGrabBars : false);
            house.setHasLowThreshold(hasLowThreshold != null ? hasLowThreshold : false);
            house.setHasWideEntrance(hasWideEntrance != null ? hasWideEntrance : false);
            
            String username = auth.getName();
            log.info("当前用户: {}", username);
            
            User seller = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("用户不存在"));
            log.info("找到用户: {}, ID: {}", seller.getUsername(), seller.getId());

            house.setSeller(seller);
            log.info("设置房源卖家完成，准备调用service层（不含文件上传）");
            
            // 调用不含文件上传的service方法
            House savedHouse = houseService.addHouse(house, null);
            log.info("房源添加完成，返回的房源ID: {}", savedHouse != null ? savedHouse.getId() : "null");

            log.info("准备重定向到 /houses");
            return "redirect:/houses";
            
        } catch (Exception e) {
            log.error("房源添加失败: {}", e.getMessage(), e);
            throw new RuntimeException("房源添加失败: " + e.getMessage());
        }
    }

    @PostMapping("/add")
    public String addHouse(@ModelAttribute @Valid HouseAddRequest request,
                           BindingResult bindingResult,
                           Authentication auth,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        log.info("=== 开始处理房源添加请求 ===");
        log.info("房源标题: {}", request.getTitle());
        log.info("房源地址: {}", request.getAddress());
        log.info("图片数量: {}", request.getImages() != null ? request.getImages().length : 0);
        
        try {
            // 验证表单数据
            if (bindingResult.hasErrors()) {
                StringBuilder errorMsg = new StringBuilder("表单验证失败: ");
                bindingResult.getFieldErrors().forEach(error -> 
                    errorMsg.append(error.getField()).append(": ").append(error.getDefaultMessage()).append("; ")
                );
                log.error(errorMsg.toString());
                redirectAttributes.addFlashAttribute("error", errorMsg.toString());
                return "redirect:/houses/add";
            }
            
            // 获取当前用户
            User seller = null;
            
            // 首先检查Spring Security认证状态
            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                String username = auth.getName();
                seller = userService.findByUsername(username).orElse(null);
            }
            
            // 如果Spring Security没有用户，检查session中的用户（微信登录）
            if (seller == null) {
                seller = (User) session.getAttribute("user");
            }
            
            // 检查用户是否登录
            if (seller == null) {
                redirectAttributes.addFlashAttribute("error", "请先登录");
                return "redirect:/auth/login";
            }
            
            log.info("当前用户: {}, ID: {}", seller.getName(), seller.getId());
            
            // 转换DTO为实体
            House house = convertToHouse(request);
            house.setSeller(seller);
            
            // 调用服务层添加房源
            House savedHouse = houseService.addHouse(house, request.getImages());
            log.info("房源添加成功，ID: {}", savedHouse.getId());
            
            redirectAttributes.addFlashAttribute("success", "房源发布成功！");
            return "redirect:/houses";
            
        } catch (Exception e) {
            log.error("房源添加失败: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", "房源发布失败: " + e.getMessage());
            return "redirect:/houses/add";
        }
    }
    
    /**
     * 将HouseAddRequest转换为House实体
     */
    private House convertToHouse(HouseAddRequest request) {
        House house = new House();
        house.setTitle(request.getTitle());
        house.setDescription(request.getDescription());
        house.setAddress(request.getAddress());
        house.setPrice(request.getPrice());
        house.setArea(request.getArea());
        house.setRoomCount(request.getRoomCount());
        house.setBathroomCount(request.getBathrooms());
        house.setFloor(request.getFloor());
        house.setTotalFloors(request.getTotalFloors());
        house.setLatitude(request.getLatitude());
        house.setLongitude(request.getLongitude());
        house.setType(request.getType());
        
        // 设置适老化设施
        house.setHasElevator(request.getHasElevator() != null ? request.getHasElevator() : false);
        house.setHasHandrail(request.getHasHandrail() != null ? request.getHasHandrail() : false);
        house.setHasNonSlipFloor(request.getHasNonSlipFloor() != null ? request.getHasNonSlipFloor() : false);
        house.setHasEmergencyCall(request.getHasEmergencyCall() != null ? request.getHasEmergencyCall() : false);
        house.setHasWheelchairAccess(request.getHasWheelchairAccess() != null ? request.getHasWheelchairAccess() : false);
        house.setHasGrabBars(request.getHasGrabBars() != null ? request.getHasGrabBars() : false);
        house.setHasLowThreshold(request.getHasLowThreshold() != null ? request.getHasLowThreshold() : false);
        house.setHasWideEntrance(request.getHasWideEntrance() != null ? request.getHasWideEntrance() : false);
        
        return house;
    }

    // 编辑房源页面
    @GetMapping("/edit/{id}")
    public String editHousePage(@PathVariable Long id, Model model, Authentication auth, HttpSession session) {
        House house = houseService.findById(id)
                .orElseThrow(() -> new RuntimeException("房源不存在"));

        // 获取当前用户
        User currentUser = null;
        
        // 首先检查Spring Security认证状态
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            String username = auth.getName();
            currentUser = userService.findByUsername(username).orElse(null);
        }
        
        // 如果Spring Security没有用户，检查session中的用户（微信登录）
        if (currentUser == null) {
            currentUser = (User) session.getAttribute("user");
        }
        
        // 检查用户是否登录
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }
        
        // 检查权限
        if (!house.getSeller().getId().equals(currentUser.getId())) {
            throw new RuntimeException("没有权限编辑此房源");
        }

        model.addAttribute("house", house);
        model.addAttribute("baiduMapAk", baiduMapAk);
        return "houses/edit";
    }

    // 处理编辑房源
    @PostMapping("/edit/{id}")
    public String updateHouse(@PathVariable Long id,
                              House house,
                              @RequestParam(value = "images", required = false) MultipartFile[] images,
                              Authentication auth,
                              HttpSession session) {
        // 获取当前用户
        User currentUser = null;
        if (auth != null && auth.isAuthenticated()) {
            // Spring Security 认证
            String username = auth.getName();
            currentUser = userService.findByUsername(username).orElse(null);
        } else {
            // 检查微信登录 session
            currentUser = (User) session.getAttribute("user");
        }
        
        // 检查用户是否登录
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        houseService.updateHouse(id, house, images, currentUser);
        return "redirect:/houses/" + id;
    }

    // 删除房源
    @GetMapping("/delete/{id}")
    public String deleteHouse(@PathVariable Long id, Authentication auth, HttpSession session) {
        // 获取当前用户
        User currentUser = null;
        
        // 首先检查Spring Security认证状态
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            String username = auth.getName();
            currentUser = userService.findByUsername(username).orElse(null);
        }
        
        // 如果Spring Security没有用户，检查session中的用户（微信登录）
        if (currentUser == null) {
            currentUser = (User) session.getAttribute("user");
        }
        
        // 检查用户是否登录
        if (currentUser == null) {
            throw new RuntimeException("请先登录");
        }

        houseService.deleteHouse(id, currentUser);
        return "redirect:/houses/my";
    }

    // 我的房源
    @GetMapping("/my")
    public String myHouses(Authentication auth, HttpSession session, Model model) {
        User user = null;
        
        // 首先尝试从session中获取微信登录的用户信息
        User sessionUser = (User) session.getAttribute("user");
        String loginType = (String) session.getAttribute("loginType");
        
        if (sessionUser != null && "wechat".equals(loginType)) {
            // 微信登录用户
            user = sessionUser;
        } else if (auth != null && auth.isAuthenticated()) {
            // Spring Security认证用户
            String username = auth.getName();
            user = userService.findByUsername(username).orElse(null);
        }

        if (user != null) {
            List<House> myHouses = houseService.findBySeller(user);
            model.addAttribute("houses", myHouses);
            
            List<Favorite> favorites = favoriteRepository.findByUser(user);
            List<House> favoriteHouses = favorites.stream()
                    .map(Favorite::getHouse)
                    .filter(java.util.Objects::nonNull)
                    .collect(Collectors.toList());
            model.addAttribute("favoriteHouses", favoriteHouses);
        } else {
            // 用户未登录，重定向到登录页面
            return "redirect:/auth/login";
        }

        return "houses/my-houses";
    }
    
    @GetMapping("/favorites/ids")
    @ResponseBody
    public List<Long> favoriteIds(Authentication auth, HttpSession session) {
        User user = null;
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            String username = auth.getName();
            user = userService.findByUsername(username).orElse(null);
        }
        if (user == null) {
            user = (User) session.getAttribute("user");
        }
        if (user == null) {
            return java.util.Collections.emptyList();
        }
        return favoriteRepository.findByUser(user).stream()
                .map(f -> f.getHouse() != null ? f.getHouse().getId() : null)
                .filter(java.util.Objects::nonNull)
                .collect(java.util.stream.Collectors.toList());
    }
    @PostMapping("/favorite/{houseId}/toggle")
    @ResponseBody
    public java.util.Map<String, Object> toggleFavorite(@PathVariable Long houseId,
                                                        Authentication auth,
                                                        HttpSession session) {
        java.util.Map<String, Object> result = new java.util.HashMap<>();
        try {
            User user = null;
            if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
                String username = auth.getName();
                user = userService.findByUsername(username).orElse(null);
            }
            if (user == null) {
                user = (User) session.getAttribute("user");
            }
            if (user == null) {
                result.put("success", false);
                result.put("message", "未登录");
                return result;
            }
            House house = houseService.findById(houseId).orElse(null);
            if (house == null) {
                result.put("success", false);
                result.put("message", "房源不存在");
                return result;
            }
            boolean exists = favoriteRepository.existsByUserAndHouse(user, house);
            if (exists) {
                favoriteRepository.deleteByUserAndHouse(user, house);
                result.put("favorited", false);
            } else {
                Favorite fav = new Favorite();
                fav.setUser(user);
                fav.setHouse(house);
                favoriteRepository.save(fav);
                result.put("favorited", true);
            }
            result.put("success", true);
            return result;
        } catch (Exception e) {
            log.error("切换收藏失败: {}", e.getMessage(), e);
            result.put("success", false);
            result.put("message", e.getMessage());
            return result;
        }
    }

    // 获取卖家的房源
    @GetMapping("/seller/{sellerId}")
    public String getSellerHouses(@PathVariable Long sellerId, Model model) {
        try {
            User seller = userService.findById(sellerId);
            if (seller == null) {
                model.addAttribute("error", "卖家不存在");
                return "error";
            }
            List<House> houses = houseService.findBySellerWithSeller(seller);
            model.addAttribute("houses", houses);
            model.addAttribute("sellerId", sellerId);
            return "houses/seller-houses";
        } catch (Exception e) {
            log.error("获取卖家房源失败: {}", e.getMessage(), e);
            model.addAttribute("error", "获取房源信息失败");
            return "error";
        }
    }

    // 图片测试页面
    @GetMapping("/debug/images")
    public String debugImages(Authentication auth, Model model) {
        String username = auth.getName();
        User user = userService.findByUsername(username).orElse(null);

        if (user != null) {
            List<House> myHouses = houseService.findBySeller(user);
            model.addAttribute("houses", myHouses);
        }

        return "debug/image-test";
    }

}
