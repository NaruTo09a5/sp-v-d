package com.demo.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.demo.pojo.ServicePackage;
import com.demo.pojo.ServicePurchaseRecord;
import com.demo.service.ServicePackageService;
import com.demo.service.ServicePurchaseRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.text.SimpleDateFormat;
import com.demo.mapper.ServicePurchaseRecordMapper;

@RestController
@RequestMapping({"/service", "/api/service"})
@CrossOrigin(origins = "*", maxAge = 3600)
public class ServiceController {

    @Autowired
    private ServicePackageService servicePackageService;
    
    @Autowired
    private ServicePurchaseRecordService servicePurchaseRecordService;
    
    @Autowired
    private ServicePurchaseRecordMapper servicePurchaseRecordMapper;

    /**
     * 获取服务套餐列表（支持分页、名称和级别搜索）
     */
    @GetMapping("/packages")
    public Map<String, Object> getServicePackageList(
            @RequestParam(name = "name", defaultValue = "") String name,
            @RequestParam(name = "level", defaultValue = "") String level,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<ServicePackage> packageList = servicePackageService.getServicePackageList(name, level, page, pageSize);
            
            // 对返回的套餐列表按ID进行额外排序，并添加enabled字段方便前端处理
            List<Map<String, Object>> sortedPackagesWithEnabled = packageList.getRecords().stream()
                .sorted(Comparator.comparing(ServicePackage::getId))
                .map(pkg -> {
                    Map<String, Object> pkgMap = new HashMap<>();
                    // 将ServicePackage对象转换为Map
                    pkgMap.put("id", pkg.getId());
                    pkgMap.put("name", pkg.getName());
                    pkgMap.put("level", pkg.getLevel());
                    pkgMap.put("price", pkg.getPrice());
                    pkgMap.put("description", pkg.getDescription());
                    pkgMap.put("features", pkg.getFeatures());
                    pkgMap.put("status", pkg.getStatus());
                    pkgMap.put("createTime", pkg.getCreateTime());
                    pkgMap.put("updateTime", pkg.getUpdateTime());
                    // 添加enabled字段，方便前端直接判断状态
                    pkgMap.put("enabled", "启用".equals(pkg.getStatus()));
                    return pkgMap;
                })
                .collect(Collectors.toList());
            
            Map<String, Object> data = new HashMap<>();
            data.put("list", sortedPackagesWithEnabled);
            data.put("total", packageList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取服务套餐列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取服务套餐列表失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 添加服务套餐
     */
    @PostMapping("/packages")
    public Map<String, Object> addServicePackage(@RequestBody Map<String, Object> requestData) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 创建服务套餐对象
            ServicePackage servicePackage = new ServicePackage();
            
            // 设置套餐名称
            if (requestData.containsKey("name")) {
                servicePackage.setName((String) requestData.get("name"));
            } else if (requestData.containsKey("套餐名称")) {
                servicePackage.setName((String) requestData.get("套餐名称"));
            }
            
            // 设置套餐级别
            if (requestData.containsKey("level")) {
                servicePackage.setLevel((String) requestData.get("level"));
            } else if (requestData.containsKey("套餐级别")) {
                servicePackage.setLevel((String) requestData.get("套餐级别"));
            }
            
            // 设置价格
            if (requestData.containsKey("price")) {
                Object priceObj = requestData.get("price");
                if (priceObj instanceof Double) {
                    servicePackage.setPrice((Double) priceObj);
                } else if (priceObj instanceof Integer) {
                    servicePackage.setPrice(((Integer) priceObj).doubleValue());
                } else if (priceObj instanceof String) {
                    servicePackage.setPrice(Double.parseDouble((String) priceObj));
                }
            } else if (requestData.containsKey("价格(元/月)")) {
                Object priceObj = requestData.get("价格(元/月)");
                if (priceObj instanceof Double) {
                    servicePackage.setPrice((Double) priceObj);
                } else if (priceObj instanceof Integer) {
                    servicePackage.setPrice(((Integer) priceObj).doubleValue());
                } else if (priceObj instanceof String) {
                    servicePackage.setPrice(Double.parseDouble((String) priceObj));
                }
            }
            
            // 设置描述
            if (requestData.containsKey("description")) {
                servicePackage.setDescription((String) requestData.get("description"));
            } else if (requestData.containsKey("套餐描述")) {
                servicePackage.setDescription((String) requestData.get("套餐描述"));
            }
            
            // 设置服务内容
            if (requestData.containsKey("features")) {
                Object featuresObj = requestData.get("features");
                if (featuresObj instanceof List) {
                    // 如果是数组，转换为逗号分隔的字符串
                    List<?> featuresList = (List<?>) featuresObj;
                    servicePackage.setFeatures(String.join(", ", featuresList.stream().map(Object::toString).toList()));
                } else {
                    // 如果是字符串，直接设置
                    servicePackage.setFeatures(featuresObj.toString());
                }
            } else if (requestData.containsKey("服务内容")) {
                Object featuresObj = requestData.get("服务内容");
                if (featuresObj instanceof List) {
                    // 如果是数组，转换为逗号分隔的字符串
                    List<?> featuresList = (List<?>) featuresObj;
                    servicePackage.setFeatures(String.join(", ", featuresList.stream().map(Object::toString).toList()));
                } else {
                    // 如果是字符串，直接设置
                    servicePackage.setFeatures(featuresObj.toString());
                }
            }
            
            // 设置状态
            if (requestData.containsKey("status")) {
                servicePackage.setStatus((String) requestData.get("status"));
            } else {
                servicePackage.setStatus("启用");
            }
            
            // 设置创建和更新时间
            servicePackage.setCreateTime(new Date());
            servicePackage.setUpdateTime(new Date());
            
            // 保存服务套餐
            boolean success = servicePackageService.save(servicePackage);
            
            if (success) {
                result.put("success", true);
                result.put("message", "添加服务套餐成功");
            } else {
                result.put("success", false);
                result.put("message", "添加服务套餐失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "添加服务套餐失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 添加服务套餐（兼容前端旧接口）
     */
    @PostMapping("/package/add")
    public Map<String, Object> addServicePackageOld(@RequestBody Map<String, Object> requestData) {
        return addServicePackage(requestData);
    }
    
    /**
     * 获取服务购买记录列表（支持分页、老人ID、老人姓名和套餐级别搜索）
     */
    @GetMapping("/purchase/records")
    public Map<String, Object> getPurchaseRecords(
            @RequestParam(name = "residentName", defaultValue = "") String residentName,
            @RequestParam(name = "residentId", required = false) Integer residentId,
            @RequestParam(name = "serviceLevel", defaultValue = "") String serviceLevel,
            @RequestParam(name = "page", defaultValue = "1") Integer page,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        try {
            IPage<ServicePurchaseRecord> recordList = servicePurchaseRecordService.getPurchaseRecordList(residentName, residentId, serviceLevel, page, pageSize);
            
            // 处理购买记录，添加服务时长和状态计算
            List<Map<String, Object>> processedRecords = recordList.getRecords().stream().map(record -> {
                Map<String, Object> recordMap = new HashMap<>();
                recordMap.put("id", record.getId());
                recordMap.put("residentId", record.getResidentId());
                recordMap.put("residentName", record.getResidentName());
                recordMap.put("roomNumber", record.getRoomNumber());
                recordMap.put("bedNumber", record.getBedNumber());
                recordMap.put("serviceId", record.getServiceId());
                recordMap.put("serviceName", record.getServiceName());
                recordMap.put("serviceLevel", record.getServiceLevel());
                recordMap.put("price", record.getPrice());
                recordMap.put("purchaseDate", record.getPurchaseDate());
                recordMap.put("expireDate", record.getExpireDate());
                recordMap.put("operator", record.getOperator());
                recordMap.put("status", record.getStatus());
                recordMap.put("createTime", record.getCreateTime());
                
                // 添加服务时长（默认1个月）
                recordMap.put("duration", 1);
                
                // 添加开始日期和结束日期
                recordMap.put("startDate", record.getPurchaseDate());
                recordMap.put("endDate", record.getExpireDate());
                
                // 生成订单号
                String orderNo = "ORD-" + new SimpleDateFormat("yyyyMMdd").format(record.getCreateTime()) + "-" + String.format("%03d", record.getId());
                recordMap.put("orderNo", orderNo);
                
                // 根据当前日期计算服务状态
                Date now = new Date();
                if (now.before(record.getExpireDate())) {
                    recordMap.put("statusText", "正在生效");
                } else {
                    recordMap.put("statusText", "已过期");
                }
                
                return recordMap;
            }).collect(Collectors.toList());
            
            Map<String, Object> data = new HashMap<>();
            data.put("list", processedRecords);
            data.put("total", recordList.getTotal());
            result.put("success", true);
            result.put("data", data);
            result.put("page", page);
            result.put("pageSize", pageSize);
            result.put("message", "获取服务购买记录列表成功");
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "获取服务购买记录列表失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 创建服务购买记录
     */
    @PostMapping("/purchase")
    public Map<String, Object> createPurchaseRecord(@RequestBody Map<String, Object> data) {
        Map<String, Object> result = new HashMap<>();
        try {
            System.out.println("接收到的购买记录数据: " + data);
            
            // 直接构建一个简单的购买记录，只包含必要的字段
            ServicePurchaseRecord record = new ServicePurchaseRecord();
            
            // 老人ID - 确保有值
            Integer residentId = 1; // 默认值
            if (data.containsKey("resident_id")) {
                Object rid = data.get("resident_id");
                if (rid instanceof Integer) {
                    residentId = (Integer) rid;
                } else if (rid instanceof String) {
                    residentId = Integer.parseInt((String) rid);
                }
            } else if (data.containsKey("residentId")) {
                Object rid = data.get("residentId");
                if (rid instanceof Integer) {
                    residentId = (Integer) rid;
                } else if (rid instanceof String) {
                    residentId = Integer.parseInt((String) rid);
                }
            }
            record.setResidentId(residentId);
            System.out.println("设置residentId: " + residentId);
            
            // 老人姓名
            String residentName = "未知";
            if (data.containsKey("resident_name")) {
                residentName = (String) data.get("resident_name");
            } else if (data.containsKey("residentName")) {
                residentName = (String) data.get("residentName");
            }
            record.setResidentName(residentName);
            System.out.println("设置residentName: " + residentName);
            
            // 服务ID
            Integer serviceId = 1; // 默认值
            if (data.containsKey("service_id")) {
                Object sid = data.get("service_id");
                if (sid instanceof Integer) {
                    serviceId = (Integer) sid;
                } else if (sid instanceof String) {
                    serviceId = Integer.parseInt((String) sid);
                }
            } else if (data.containsKey("servicePackageId")) {
                Object sid = data.get("servicePackageId");
                if (sid instanceof Integer) {
                    serviceId = (Integer) sid;
                } else if (sid instanceof String) {
                    serviceId = Integer.parseInt((String) sid);
                }
            } else if (data.containsKey("serviceId")) { // 添加对serviceId字段的检查
                Object sid = data.get("serviceId");
                if (sid instanceof Integer) {
                    serviceId = (Integer) sid;
                } else if (sid instanceof String) {
                    serviceId = Integer.parseInt((String) sid);
                }
            }
            record.setServiceId(serviceId);
            System.out.println("设置serviceId: " + serviceId);
            
            // 服务名称
            String serviceName = "服务";
            if (data.containsKey("service_name")) {
                serviceName = (String) data.get("service_name");
            } else if (data.containsKey("servicePackageName")) {
                serviceName = (String) data.get("servicePackageName");
            } else if (data.containsKey("serviceName")) { // 添加对serviceName字段的检查
                serviceName = (String) data.get("serviceName");
            }
            record.setServiceName(serviceName);
            System.out.println("设置serviceName: " + serviceName);
            
            // 价格
            Double price = 0.0;
            if (data.containsKey("price")) {
                Object p = data.get("price");
                if (p instanceof Double) {
                    price = (Double) p;
                } else if (p instanceof Integer) {
                    price = ((Integer) p).doubleValue();
                } else if (p instanceof String) {
                    price = Double.parseDouble((String) p);
                }
            }
            record.setPrice(price);
            System.out.println("设置price: " + price);
            
            // 操作人
            String operator = residentName;
            if (data.containsKey("operator")) {
                operator = (String) data.get("operator");
            }
            record.setOperator(operator);
            System.out.println("设置operator: " + operator);
            
            // 状态
            String status = "有效";
            if (data.containsKey("status")) {
                status = (String) data.get("status");
            }
            record.setStatus(status);
            System.out.println("设置status: " + status);
            
            // 房间号
            String roomNumber = "";
            if (data.containsKey("room_number")) {
                roomNumber = (String) data.get("room_number");
            } else if (data.containsKey("roomNumber")) {
                roomNumber = (String) data.get("roomNumber");
            }
            record.setRoomNumber(roomNumber);
            System.out.println("设置 roomNumber: " + roomNumber);
            
            // 床位号
            String bedNumber = "";
            if (data.containsKey("bed_number")) {
                bedNumber = (String) data.get("bed_number");
            } else if (data.containsKey("bedNumber")) {
                bedNumber = (String) data.get("bedNumber");
            }
            record.setBedNumber(bedNumber);
            System.out.println("设置 bedNumber: " + bedNumber);
            
            // 服务等级
            String serviceLevel = "";
            if (data.containsKey("service_level")) {
                serviceLevel = (String) data.get("service_level");
            } else if (data.containsKey("serviceLevel")) {
                serviceLevel = (String) data.get("serviceLevel");
            }
            record.setServiceLevel(serviceLevel);
            System.out.println("设置 serviceLevel: " + serviceLevel);
            
            // 其他字段
            record.setPurchaseDate(new Date());
            record.setExpireDate(new Date(System.currentTimeMillis() + 31L * 24 * 60 * 60 * 1000));
            record.setCreateTime(new Date());
            
            // 使用底层Mapper直接插入，确保所有字段都被包含
            boolean success = servicePurchaseRecordMapper.insert(record) > 0;
            System.out.println("保存结果: " + success);
            if (success) {
                result.put("success", true);
                result.put("message", "服务购买成功");
            } else {
                result.put("success", false);
                result.put("message", "服务购买失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "服务购买失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 删除服务套餐
     */
    @DeleteMapping("/package/delete/{id}")
    public Map<String, Object> deleteServicePackage(@PathVariable("id") Integer id) {
        Map<String, Object> result = new HashMap<>();
        try {
            boolean success = servicePackageService.removeById(id);
            result.put("success", success);
            if (success) {
                result.put("message", "删除服务套餐成功");
            } else {
                result.put("message", "删除服务套餐失败：套餐不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "删除服务套餐失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 删除服务套餐（RESTful规范）
     */
    @DeleteMapping("/packages/{id}")
    public Map<String, Object> deleteServicePackageRest(@PathVariable("id") Integer id) {
        return deleteServicePackage(id);
    }
    
    /**
     * 更新服务套餐状态
     */
    @RequestMapping(value = "/package/status/{id}", method = {RequestMethod.PUT, RequestMethod.POST})
    public Map<String, Object> updateServicePackageStatus(@PathVariable("id") Integer id,
                                                         @RequestBody(required = false) Map<String, Object> data,
                                                         @RequestParam(required = false) Boolean enabled,
                                                         @RequestParam(required = false) String status) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 确定状态值，支持多种参数来源和格式
            Boolean isEnabled = null;
            
            // 1. 优先从请求体获取enabled字段
            if (data != null && data.containsKey("enabled")) {
                Object enabledObj = data.get("enabled");
                if (enabledObj instanceof Boolean) {
                    isEnabled = (Boolean) enabledObj;
                } else if (enabledObj instanceof String) {
                    isEnabled = "true".equals(enabledObj) || "1".equals(enabledObj);
                } else if (enabledObj instanceof Number) {
                    isEnabled = ((Number) enabledObj).intValue() == 1;
                }
            }
            
            // 2. 从查询参数获取enabled字段
            if (isEnabled == null && enabled != null) {
                isEnabled = enabled;
            }
            
            // 3. 从查询参数获取status字段
            if (isEnabled == null && status != null) {
                isEnabled = !"禁用".equals(status) && !"disable".equals(status) && !"false".equals(status) && !"0".equals(status);
            }
            
            // 4. 从请求体获取status字段
            if (isEnabled == null && data != null && data.containsKey("status")) {
                Object statusObj = data.get("status");
                if (statusObj instanceof String) {
                    isEnabled = !"禁用".equals(statusObj) && !"disable".equals(statusObj) && !"false".equals(statusObj) && !"0".equals(statusObj);
                } else if (statusObj instanceof Boolean) {
                    isEnabled = (Boolean) statusObj;
                } else if (statusObj instanceof Number) {
                    isEnabled = ((Number) statusObj).intValue() == 1;
                }
            }
            
            // 更新状态
            ServicePackage servicePackage = servicePackageService.getById(id);
            if (servicePackage != null) {
                servicePackage.setStatus(isEnabled ? "启用" : "禁用");
                boolean success = servicePackageService.updateById(servicePackage);
                result.put("success", success);
                if (success) {
                    result.put("message", "状态更新成功");
                } else {
                    result.put("message", "状态更新失败");
                }
            } else {
                result.put("success", false);
                result.put("message", "套餐不存在");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "状态更新失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 更新服务套餐状态（RESTful规范）
     */
    @PutMapping("/packages/{id}/status")
    public Map<String, Object> updateServicePackageStatusRest(@PathVariable("id") Integer id, @RequestBody Map<String, Object> data) {
        return updateServicePackageStatus(id, data, null, null);
    }
    
    /**
     * 编辑服务套餐
     */
    @PutMapping("/package/update")
    public Map<String, Object> updateServicePackage(@RequestBody Map<String, Object> requestData) {
        Map<String, Object> result = new HashMap<>();
        try {
            // 获取套餐ID
            Integer id = null;
            if (requestData.containsKey("id")) {
                id = getIntegerFromObject(requestData.get("id"));
            }
            
            if (id == null) {
                result.put("success", false);
                result.put("message", "缺少套餐ID");
                return result;
            }
            
            // 获取套餐对象
            ServicePackage servicePackage = servicePackageService.getById(id);
            if (servicePackage == null) {
                result.put("success", false);
                result.put("message", "套餐不存在");
                return result;
            }
            
            // 更新套餐信息
            // 设置套餐名称
            if (requestData.containsKey("name")) {
                servicePackage.setName((String) requestData.get("name"));
            } else if (requestData.containsKey("套餐名称")) {
                servicePackage.setName((String) requestData.get("套餐名称"));
            }
            
            // 设置套餐级别
            if (requestData.containsKey("level")) {
                servicePackage.setLevel((String) requestData.get("level"));
            } else if (requestData.containsKey("套餐级别")) {
                servicePackage.setLevel((String) requestData.get("套餐级别"));
            }
            
            // 设置价格
            if (requestData.containsKey("price")) {
                Object priceObj = requestData.get("price");
                if (priceObj instanceof Double) {
                    servicePackage.setPrice((Double) priceObj);
                } else if (priceObj instanceof Integer) {
                    servicePackage.setPrice(((Integer) priceObj).doubleValue());
                } else if (priceObj instanceof String) {
                    servicePackage.setPrice(Double.parseDouble((String) priceObj));
                }
            } else if (requestData.containsKey("价格(元/月)")) {
                Object priceObj = requestData.get("价格(元/月)");
                if (priceObj instanceof Double) {
                    servicePackage.setPrice((Double) priceObj);
                } else if (priceObj instanceof Integer) {
                    servicePackage.setPrice(((Integer) priceObj).doubleValue());
                } else if (priceObj instanceof String) {
                    servicePackage.setPrice(Double.parseDouble((String) priceObj));
                }
            }
            
            // 设置描述
            if (requestData.containsKey("description")) {
                servicePackage.setDescription((String) requestData.get("description"));
            } else if (requestData.containsKey("套餐描述")) {
                servicePackage.setDescription((String) requestData.get("套餐描述"));
            }
            
            // 设置服务内容
            if (requestData.containsKey("features")) {
                Object featuresObj = requestData.get("features");
                if (featuresObj instanceof List) {
                    // 如果是数组，转换为逗号分隔的字符串
                    List<?> featuresList = (List<?>) featuresObj;
                    servicePackage.setFeatures(String.join(", ", featuresList.stream().map(Object::toString).toList()));
                } else {
                    // 如果是字符串，直接设置
                    servicePackage.setFeatures(featuresObj.toString());
                }
            } else if (requestData.containsKey("服务内容")) {
                Object featuresObj = requestData.get("服务内容");
                if (featuresObj instanceof List) {
                    // 如果是数组，转换为逗号分隔的字符串
                    List<?> featuresList = (List<?>) featuresObj;
                    servicePackage.setFeatures(String.join(", ", featuresList.stream().map(Object::toString).toList()));
                } else {
                    // 如果是字符串，直接设置
                    servicePackage.setFeatures(featuresObj.toString());
                }
            }
            
            // 设置状态
            if (requestData.containsKey("status")) {
                servicePackage.setStatus((String) requestData.get("status"));
            } else if (requestData.containsKey("enabled")) {
                Boolean enabled = (Boolean) requestData.get("enabled");
                servicePackage.setStatus(enabled ? "启用" : "禁用");
            }
            
            // 设置更新时间
            servicePackage.setUpdateTime(new Date());
            
            // 保存服务套餐
            boolean success = servicePackageService.updateById(servicePackage);
            
            result.put("success", success);
            if (success) {
                result.put("message", "更新服务套餐成功");
            } else {
                result.put("message", "更新服务套餐失败");
            }
        } catch (Exception e) {
            e.printStackTrace();
            result.put("success", false);
            result.put("message", "更新服务套餐失败：" + e.getMessage());
        }
        return result;
    }
    
    /**
     * 编辑服务套餐（RESTful规范）
     */
    @PutMapping("/packages/{id}")
    public Map<String, Object> updateServicePackageRest(@PathVariable("id") Integer id, @RequestBody Map<String, Object> requestData) {
        // 将id添加到requestData中，复用updateServicePackage方法
        requestData.put("id", id);
        return updateServicePackage(requestData);
    }
    
    /**
     * 将Object转换为Integer
     */
    private Integer getIntegerFromObject(Object obj) {
        if (obj == null) {
            return null;
        }
        
        if (obj instanceof Integer) {
            return (Integer) obj;
        } else if (obj instanceof Long) {
            return ((Long) obj).intValue();
        } else if (obj instanceof Double) {
            return ((Double) obj).intValue();
        } else if (obj instanceof Float) {
            return ((Float) obj).intValue();
        } else if (obj instanceof String) {
            try {
                return Integer.parseInt((String) obj);
            } catch (NumberFormatException e) {
                return null;
            }
        }
        
        return null;
    }
}