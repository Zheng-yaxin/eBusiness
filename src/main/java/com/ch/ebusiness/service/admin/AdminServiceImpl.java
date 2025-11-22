package com.ch.ebusiness.service.admin;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.ch.ebusiness.entity.AUser;
import com.ch.ebusiness.repository.admin.AdminRepository;
@Service
public class AdminServiceImpl implements AdminService{
	@Autowired
	private PasswordEncoder passwordEncoder;

	@Override
	public String login(AUser aUser, HttpSession session, Model model) {
		List<AUser> list = adminRepository.login(aUser.getAname()); // 修改repository只查询用户名
		if(list.size() > 0 && passwordEncoder.matches(aUser.getApwd(), list.get(0).getApwd())) {
			session.setAttribute("auser", list.get(0));
			return "forward:/goods/selectAllGoodsByPage?currentPage=1&act=select";
		} else {
			model.addAttribute("errorMessage", "用户名或密码错误！");
			return "admin/login";
		}
	}
}
