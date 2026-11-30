<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>로그인</title>
	<style>
		:root{--p:#0D6EFD;--d:#14161a;--g:#f5f6f8;--t:#555}
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:var(--g)}a{text-decoration:none;color:inherit}
		.logo{font-weight:800;font-size:20px}.logo b{color:var(--p)}
		.btn{padding:10px 20px;border-radius:8px;border:1px solid var(--d);background:#fff;cursor:pointer;font-size:14px}
		.btn.p{background:var(--p);border-color:var(--p);color:#fff}
		header{display:flex;align-items:center;justify-content:space-between;padding:16px 6%;background:#fff;border-bottom:1px solid #eee}
		.auth-wrap{display:flex;justify-content:center;padding:60px 16px}
		.panel{background:#fff;border-radius:16px;padding:32px;width:100%;max-width:420px}
		.panel h2{font-size:24px;margin-bottom:6px}.panel .desc{color:var(--t);font-size:14px;margin-bottom:24px}
		.field{margin-bottom:16px}.field label{display:block;font-size:13px;font-weight:600;margin-bottom:6px}
		.field input[type=text],.field input[type=password]{width:100%;padding:11px 12px;border:1px solid #ddd;border-radius:8px;font-size:14px}
		.field input:focus{outline:none;border-color:var(--p)}
		.btn.full{width:100%;padding:12px;margin-top:8px}
		.link{text-align:center;margin-top:18px;font-size:14px;color:var(--t)}.link a{color:var(--p);font-weight:600}
	</style>
	<script>
		function login() {
			const form = document.loginForm;
			
			if (form.userId.value == "") {
				alert("아이디를 입력하세요.");
				form.userId.focus();
				return false;
			}
			if (form.password.value == "") {
				alert("비밀번호를 입력하세요.");
				form.password.focus();
				return false;
			}
			form.submit();
		}
	</script>
</head>
<body>
	<header>
		<a href="<c:url value='/main/mainHome' />" class="logo">PT<b>Manager</b></a>
		<button class="btn p" onclick="location.href='<c:url value='/user/register' />'">회원가입</button>
	</header>
	
	<div class="auth-wrap">
		<div class="panel">
			<h2>로그인</h2>
			<p class="desc">PT 관리 플랫폼에 오신 것을 환영합니다.</p>
			<!-- login form -->
			<form name="loginForm" method="POST" action="<c:url value='/user/login' />">
				<div class="field">
					<label>아이디</label>
					<input type="text" name="userId" />
				</div>
				<div class="field">
					<label>비밀번호</label>
					<input type="password" name="password" />
				</div>
				<button type="button" class="btn p full" onClick="login()">로그인</button>
			</form>
			<div class="link">
				아직 계정이 없으신가요? <a href="<c:url value='/user/register' />">회원가입</a>
			</div>
		</div>
	</div>
</body>
</html>