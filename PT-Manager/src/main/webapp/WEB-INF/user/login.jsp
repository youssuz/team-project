<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>로그인</title>
	<link href="<c:url value='/css/login.css' />" rel="stylesheet">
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
			
			<c:if test="${loginFailed}">
				<div class="msg err">${errorMessage}</div>
			</c:if>
			
			<!-- login form -->
			<form name="loginForm" method="POST" action="<c:url value='/user/login' />">
				<div class="field">
					<label>아이디</label>
					<input type="text" name="userId" value="${userId}" />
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