<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>회원가입</title>
<style>
	:root{--p:#0D6EFD;--d:#14161a;--g:#f5f6f8;--t:#555}
	*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
	body{color:var(--d);background:var(--g)}a{text-decoration:none;color:inherit}
	.logo{font-weight:800;font-size:20px}.logo b{color:var(--p)}
	.btn{padding:10px 20px;border-radius:8px;border:1px solid var(--d);background:#fff;cursor:pointer;font-size:14px}
	.btn.p{background:var(--p);border-color:var(--p);color:#fff}
	header{display:flex;align-items:center;justify-content:space-between;padding:16px 6%;background:#fff;border-bottom:1px solid #eee}
	.auth-wrap{display:flex;justify-content:center;padding:50px 16px}
	.panel{background:#fff;border-radius:16px;padding:32px;width:100%;max-width:480px}
	.panel h2{font-size:24px;margin-bottom:6px}.panel .desc{color:var(--t);font-size:14px;margin-bottom:24px}
	.field{margin-bottom:16px}.field label{display:block;font-size:13px;font-weight:600;margin-bottom:6px}
	.field input[type=text],.field input[type=password]{width:100%;padding:11px 12px;border:1px solid #ddd;border-radius:8px;font-size:14px}
	.field input:focus{outline:none;border-color:var(--p)}
	.field .hint{font-size:12px;color:var(--t);margin-top:4px}
	.role-group{display:grid;grid-template-columns:repeat(3,1fr);gap:10px}
	.role-group label{margin:0;font-weight:500;cursor:pointer}
	.role-group input{display:none}
	.role-group span{display:block;text-align:center;padding:12px 6px;border:2px solid #eee;border-radius:10px;font-size:14px}
	.role-group input:checked + span{border-color:var(--p);background:#e8f0ff;color:var(--p);font-weight:700}
	.error{background:#ffe9e9;color:#c62828;padding:10px 14px;border-radius:10px;font-size:13px;margin-bottom:16px}
	.btn.full{width:100%;padding:12px;margin-top:8px}
	.link{text-align:center;margin-top:18px;font-size:14px;color:var(--t)}.link a{color:var(--p);font-weight:600}
</style>
<script>
	function userCreate() {
		const form = document.registerForm;
		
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
		if (form.password2.value == "") {
			alert("비밀번호를 입력하세요.");
			form.password2.focus();
			return false;
		}
		
		if (form.password.value != form.password2.value) {
			alert("비밀번호가 일치하지 않습니다.");
			form.password2.focus();
			return false;
		}
		
		if (form.name.value == "") {
			alert("이름을 입력하세요.");
			form.name.focus();
			return false;
		}
		if (form.email.value == "") {
			alert("이메일을 입력하세요.");
			form.email.focus();
			return false;
		}
		
		var emailExp = /^[A-Za-z0-9_\.\-]+@[A-Za-z0-9\-]+(\.[A-Za-z0-9\-]+)+$/;
		if (emailExp.test(form.email.value) == false) {
			alert("이메일 형식이 올바르지 않습니다.");
			form.email.focus();
			return false;
		}
		
		if (form.phone.value == "") {
			alert("전화번호를 입력하세요.");
			form.phone.focus();
			return false;
		}
		
		var phoneExp = /^\d{2,3}-\d{3,4}-\d{4}$/;
		if (phoneExp.test(form.phone.value) == false) {
			alert("전화번호 형식이 올바르지 않습니다.");
			form.phone.focus();
			return false;
		}
	
		if (form.height.value == "") {
			alert("키를 입력하세요.\n(소수점 이하 2자리까지만 입력 가능)");
			form.height.focus();
			return false;
		}
		// 키 입력 값이 소수점 이하 2자리 이하인지 검증해야 됨
		
		var heightExp = /^\d{2,3}(\.\d{1,2})?$/;
		if (heightExp.test(form.height.value) == false) {
			alert("키 형식이 올바르지 않습니다.");
			form.height.focus();
			return false;
		}
		form.submit();
	}
</script>
</head>
<body>
	<header>
		<a href="<c:url value='/' />" class="logo">PT<b>Manager</b></a>
		<button class="btn" onclick="location.href='<c:url value='/user/login' />'">로그인</button>
	</header>

	<div class="auth-wrap">
		<div class="panel">
			<h2>회원가입</h2>
			<p class="desc">역할을 선택하고 기본 정보를 입력해주세요.</p>
			<!-- registration form -->
			<form name="registerForm" method="POST" action="<c:url value='/user/register' />">
				<!-- 회원가입이 실패한 경우 exception 객체에 저장된 오류 메시지를 출력 -->
				<c:if test="${registerFailed}">
					<div class="error">${exception.message}</div>
				</c:if>

				<div class="field">
					<label>역할</label>
					<div class="role-group">
						<label><input type="radio" name="role" value="MEMBER" <c:if test="${!registerFailed || account.role == 'MEMBER'}">checked</c:if>><span>일반 회원</span></label>
						<label><input type="radio" name="role" value="PTMEMBER" <c:if test="${registerFailed && account.role == 'PTMEMBER'}">checked</c:if>><span>PT 회원</span></label>
						<label><input type="radio" name="role" value="TRAINER" <c:if test="${registerFailed && account.role == 'TRAINER'}">checked</c:if>><span>트레이너</span></label>
					</div>
				</div>
				<div class="field">
					<label>아이디</label>
					<input type="text" name="userId" <c:if test="${registerFailed}">value="${account.userId}"</c:if> />
				</div>
				<div class="field">
					<label>비밀번호</label>
					<input type="password" name="password" <c:if test="${registerFailed}">value="${account.password}"</c:if> />
				</div>
				<div class="field">
					<label>비밀번호 확인</label>
					<input type="password" name="password2" autocomplete="new-password" />
				</div>
				<div class="field">
					<label>이름</label>
					<input type="text" name="name" <c:if test="${registerFailed}">value="${account.name}"</c:if> />
				</div>
				<div class="field">
					<label>이메일</label>
					<input type="text" name="email" <c:if test="${registerFailed}">value="${account.email}"</c:if> />
				</div>
				<div class="field">
					<label>전화번호</label>
					<input type="text" name="phone" placeholder="010-1234-5678" <c:if test="${registerFailed}">value="${account.phone}"</c:if> />
				</div>
				<div class="field">
					<label>키 (cm)</label>
					<input type="text" name="height" placeholder="175.5" <c:if test="${registerFailed}">value="${account.height}"</c:if> />
					<div class="hint">소수점 이하 2자리까지 입력 가능</div>
				</div>
				<button type="button" class="btn p full" onClick="userCreate()">회원가입</button>
			</form>
			<div class="link">
				이미 계정이 있으신가요? <a href="<c:url value='/user/login' />">로그인</a>
			</div>
		</div>
	</div>
</body>
</html>
