package com.ch.ebusiness.service.before;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import com.ch.ebusiness.repository.admin.GoodsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;

import com.ch.ebusiness.entity.Goods;
import com.ch.ebusiness.entity.Order;
import com.ch.ebusiness.repository.before.CartRepository;
import com.ch.ebusiness.repository.before.IndexRepository;
import com.ch.ebusiness.util.MD5Util;
import com.ch.ebusiness.util.MyUtil;

@Service
public class CartServiceImpl implements CartService{
	@Autowired
	private CartRepository cartRepository;
	@Autowired
	private IndexRepository indexRepository;
	@Autowired
	private GoodsRepository goodsRepository;

	@Override
	public String putCart(Goods goods, Model model, HttpSession session) {
		Integer uid = MyUtil.getUser(session).getId();
		//如果商品已在购物车，只更新购买数量
		if(cartRepository.isPutCart(uid, goods.getId()).size() > 0) {
			cartRepository.updateCart(uid, goods.getId(), goods.getBuyNumber());
		}else {//新增到购物车
			cartRepository.putCart(uid, goods.getId(), goods.getBuyNumber());
		}
		//跳转到查询购物车
		return "forward:/cart/selectCart";
	}
	@Override
	public String selectCart(Model model, HttpSession session, String act) {
		List<Map<String, Object>> list = cartRepository.selectCart(MyUtil.getUser(session).getId());
		double sum = 0;
		for (Map<String, Object> map : list) {
			sum = sum + (Double)map.get("smallsum");
		}
		model.addAttribute("total", sum);
		model.addAttribute("cartlist", list);
		//广告区商品
		model.addAttribute("advertisementGoods", indexRepository.selectAdvertisementGoods());
		//导航栏商品类型
		model.addAttribute("goodsType", indexRepository.selectGoodsType());
		if("toCount".equals(act)) {//去结算页面
			return "user/count";
		}
		return "user/cart";
	}
	@Override
	public String deleteCart(HttpSession session, Integer gid) {
		Integer uid = MyUtil.getUser(session).getId();
		cartRepository.deleteAgoods(uid, gid);
		return "forward:/cart/selectCart";
	}
	@Override
	public String clearCart(HttpSession session) {
		cartRepository.clear(MyUtil.getUser(session).getId());
		return "forward:/cart/selectCart";
	}
	@Override
	@Transactional
	public String submitOrder(Order order, Model model, HttpSession session) {
		Integer uid = MyUtil.getUser(session).getId();
		order.setBusertable_id(uid);

		// 检查库存是否充足（修正版本）
		List<Map<String,Object>> cartItems = cartRepository.selectCart(uid);
		for (Map<String, Object> item : cartItems) {
			// 获取商品ID和购买数量
			Integer goodsId = (Integer) item.get("id"); // 从购物车项中获取商品ID
			Integer buyNum = (Integer) item.get("shoppingnum");

			Goods goods = goodsRepository.selectAGoods(goodsId);
			if (goods == null) {
				model.addAttribute("errorMsg", "商品不存在，无法下单");
				return "user/count";
			}

			// 库存检查（使用stock字段）
			if (goods.getStock() < buyNum) {
				model.addAttribute("errorMsg", "商品《" + goods.getGname() + "》库存不足，无法下单");
				return "user/count";
			}
		}

		// 生成订单（后续逻辑保持不变）
		cartRepository.addOrder(order);
		cartRepository.addOrderDetail(order.getId(), uid);

		// 扣减库存（修正为stock字段）
		List<Map<String,Object>> listGoods = cartRepository.selectGoodsShop(uid);
		for (Map<String, Object> map : listGoods) {
			// 确保map中的键与SQL参数匹配
			Map<String, Object> stockParam = new HashMap<>();
			stockParam.put("goodstable_id", map.get("gid")); // 商品ID
			stockParam.put("shoppingnum", map.get("gshoppingnum")); // 购买数量
			cartRepository.updateStock(stockParam); // 调用更新库存的方法
		}

		cartRepository.clear(uid);
		model.addAttribute("order", order);
		return "user/pay";
	}
	@Override
	public String pay(Order order) {
		cartRepository.pay(order.getId());
		return "ok";
	}
	@Override
	public String myFocus(Model model, HttpSession session) {
		//广告区商品
		model.addAttribute("advertisementGoods", indexRepository.selectAdvertisementGoods());
		//导航栏商品类型
		model.addAttribute("goodsType", indexRepository.selectGoodsType());
		model.addAttribute("myFocus", cartRepository.myFocus(MyUtil.getUser(session).getId()));
		return "user/myFocus";
	}
	@Override
	public String myOder(Model model, HttpSession session) {
		//广告区商品
		model.addAttribute("advertisementGoods", indexRepository.selectAdvertisementGoods());
		//导航栏商品类型
		model.addAttribute("goodsType", indexRepository.selectGoodsType());
		model.addAttribute("myOrder", cartRepository.myOrder(MyUtil.getUser(session).getId()));
		return "user/myOrder";
	}
	@Override
	public String orderDetail(Model model, Integer id) {
		model.addAttribute("orderDetail", cartRepository.orderDetail(id));
		return "user/orderDetail";
	}
	@Override
	public String updateUpwd(HttpSession session, String bpwd) {
		Integer uid = MyUtil.getUser(session).getId();
		cartRepository.updateUpwd(uid, MD5Util.MD5(bpwd));
		return "forward:/user/toLogin";
	}

}
