#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Uni-Bounty 通关自动化测试脚本
测试所有关键检查点
"""

import requests
import json
import time
from concurrent.futures import ThreadPoolExecutor, as_completed

# 配置
GATEWAY_URL = "http://localhost:8080"
NACOS_URL = "http://127.0.0.1:8848"

class Colors:
    GREEN = '\033[92m'
    RED = '\033[91m'
    YELLOW = '\033[93m'
    BLUE = '\033[94m'
    END = '\033[0m'

def print_success(msg):
    print(f"{Colors.GREEN}✓ {msg}{Colors.END}")

def print_error(msg):
    print(f"{Colors.RED}✗ {msg}{Colors.END}")

def print_info(msg):
    print(f"{Colors.BLUE}ℹ {msg}{Colors.END}")

def print_warning(msg):
    print(f"{Colors.YELLOW}⚠ {msg}{Colors.END}")

# ============================================
# 检查点 1: Nacos 服务注册
# ============================================
def check_nacos_services():
    print("\n" + "="*60)
    print("检查点 1: Nacos 服务注册")
    print("="*60)
    
    try:
        url = f"{NACOS_URL}/nacos/v1/ns/instance/list"
        services = ['bounty-gateway', 'bounty-user', 'bounty-task', 'bounty-wallet']
        
        all_ok = True
        for service in services:
            params = {'serviceName': service}
            response = requests.get(url, params=params, timeout=5)
            
            if response.status_code == 200:
                data = response.json()
                if data.get('hosts'):
                    print_success(f"{service} 已注册,实例数: {len(data['hosts'])}")
                else:
                    print_error(f"{service} 未注册")
                    all_ok = False
            else:
                print_error(f"{service} 查询失败: {response.status_code}")
                all_ok = False
        
        return all_ok
    
    except Exception as e:
        print_error(f"连接 Nacos 失败: {e}")
        print_warning("请确保 Nacos 已启动: http://127.0.0.1:8848/nacos")
        return False

# ============================================
# 检查点 2: OSS 文件上传
# ============================================
def check_oss_upload():
    print("\n" + "="*60)
    print("检查点 2: OSS 文件上传")
    print("="*60)
    
    print_warning("OSS 上传需要真实凭证,此项需手动测试")
    print_info("测试步骤:")
    print_info("1. 在 Nacos 配置 bounty-task.yaml")
    print_info("2. 使用 Postman 上传图片到 POST /tasks")
    print_info("3. 检查返回的 imageUrl 是否有效")
    return None

# ============================================
# 检查点 3: Redis + Sentinel
# ============================================
def check_redis_and_sentinel():
    print("\n" + "="*60)
    print("检查点 3: Redis 缓存 + Sentinel 限流")
    print("="*60)
    
    # 3.1 发布任务
    print_info("步骤 1: 发布测试任务")
    url = f"{GATEWAY_URL}/tasks/json"
    headers = {"X-User-Id": "1", "Content-Type": "application/json"}
    data = {
        "title": "并发测试任务",
        "description": "用于测试 Redis 和 Sentinel",
        "bounty": 30.00,
        "deadline": "2025-12-31T23:59:59"
    }
    
    try:
        response = requests.post(url, headers=headers, json=data, timeout=5)
        if response.status_code == 200:
            result = response.json()
            task_id = result['data']['id']
            print_success(f"任务发布成功,ID: {task_id}")
            print_info(f"请在 Redis 中检查: redis-cli> HGETALL task:{task_id}")
        else:
            print_error(f"任务发布失败: {response.text}")
            return False
    except Exception as e:
        print_error(f"发布任务失败: {e}")
        return False
    
    # 3.2 并发抢单测试 Sentinel
    print_info("\n步骤 2: 并发抢单测试 (50线程)")
    grab_url = f"{GATEWAY_URL}/tasks/{task_id}/grab"
    
    success_count = 0
    blocked_count = 0
    error_count = 0
    
    def grab_task(user_id):
        try:
            headers = {"X-User-Id": str(user_id)}
            response = requests.post(grab_url, headers=headers, timeout=5)
            return response.status_code, response.text
        except Exception as e:
            return 0, str(e)
    
    print_info("发送 50 个并发请求...")
    with ThreadPoolExecutor(max_workers=50) as executor:
        futures = [executor.submit(grab_task, 100+i) for i in range(50)]
        
        for future in as_completed(futures):
            status_code, text = future.result()
            if status_code == 200:
                success_count += 1
            elif status_code == 429:
                blocked_count += 1
            else:
                error_count += 1
    
    print(f"\n结果统计:")
    print_success(f"成功通过: {success_count} 个")
    print_warning(f"Sentinel拦截: {blocked_count} 个")
    if error_count > 0:
        print_error(f"请求失败: {error_count} 个")
    
    if blocked_count > 0:
        print_success("Sentinel 限流生效 ✓")
        return True
    else:
        print_warning("未检测到限流,请检查 SentinelConfig 配置")
        return False

# ============================================
# 检查点 4: Seata 分布式事务回滚
# ============================================
def check_seata_rollback():
    print("\n" + "="*60)
    print("检查点 4: Seata 分布式事务回滚")
    print("="*60)
    
    print_warning("需要手动操作:")
    print_info("场景 A: 停止 Wallet 服务测试")
    print_info("  1. 停止 bounty-wallet 服务")
    print_info("  2. 调用: POST /tasks/1/complete?simulateError=false")
    print_info("  3. 检查 task 表的 status 是否回滚到 IN_PROGRESS")
    
    print_info("\n场景 B: 模拟钱包异常测试 (推荐)")
    print_info("  1. 确保所有服务运行中")
    print_info("  2. 调用: POST /tasks/1/complete?simulateError=true")
    print_info("  3. 查看日志中的全局事务 XID")
    print_info("  4. 检查数据库是否完全回滚")
    
    # 提供测试脚本
    print_info("\n自动化测试脚本:")
    print(f"""
curl -X POST "{GATEWAY_URL}/tasks/1/complete?simulateError=true" \\
     -H "X-User-Id: 1"
    """)
    
    return None

# ============================================
# 检查点 5: RocketMQ 消息
# ============================================
def check_rocketmq():
    print("\n" + "="*60)
    print("检查点 5: RocketMQ 消息队列")
    print("="*60)
    
    print_warning("需要访问 RocketMQ Dashboard 验证:")
    print_info("1. 启动 Dashboard: java -jar rocketmq-dashboard.jar --server.port=8070")
    print_info("2. 访问: http://localhost:8070")
    print_info("3. 检查 Topic: TASK_GRABBED")
    print_info("4. 查看消息堆积和消费记录")
    
    # 触发消息发送
    print_info("\n尝试触发抢单消息...")
    url = f"{GATEWAY_URL}/tasks/json"
    headers = {"X-User-Id": "1", "Content-Type": "application/json"}
    data = {
        "title": "MQ测试任务",
        "description": "测试 RocketMQ",
        "bounty": 20.00
    }
    
    try:
        # 发布任务
        response = requests.post(url, headers=headers, json=data, timeout=5)
        if response.status_code == 200:
            task_id = response.json()['data']['id']
            
            # 抢单
            grab_url = f"{GATEWAY_URL}/tasks/{task_id}/grab"
            grab_response = requests.post(grab_url, headers={"X-User-Id": "999"}, timeout=5)
            
            if grab_response.status_code == 200:
                print_success(f"抢单成功,已发送消息到 RocketMQ")
                print_info("等待 3 秒后检查数据库...")
                time.sleep(3)
                print_info("请在 MySQL 中验证: SELECT * FROM task WHERE id=" + str(task_id))
                return True
            else:
                print_error("抢单失败")
                return False
    except Exception as e:
        print_error(f"RocketMQ 测试失败: {e}")
        return False

# ============================================
# 主函数
# ============================================
def main():
    print(Colors.BLUE)
    print("="*60)
    print("   Uni-Bounty 通关自动化测试")
    print("="*60)
    print(Colors.END)
    
    results = {}
    
    # 执行所有检查
    results['nacos'] = check_nacos_services()
    results['oss'] = check_oss_upload()
    results['redis_sentinel'] = check_redis_and_sentinel()
    results['seata'] = check_seata_rollback()
    results['rocketmq'] = check_rocketmq()
    
    # 总结
    print("\n" + "="*60)
    print("通关检查总结")
    print("="*60)
    
    passed = 0
    total = 0
    
    for name, result in results.items():
        if result is not None:
            total += 1
            if result:
                passed += 1
                print_success(f"{name}: PASS")
            else:
                print_error(f"{name}: FAIL")
        else:
            print_warning(f"{name}: 需要手动验证")
    
    if total > 0:
        print(f"\n自动化测试通过率: {passed}/{total} ({passed*100//total}%)")
    
    print("\n" + Colors.BLUE + "完整检查清单请查看: 通关检查清单.md" + Colors.END)

if __name__ == "__main__":
    main()
