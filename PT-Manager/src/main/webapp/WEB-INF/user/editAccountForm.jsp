<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>회원 정보 수정</title>
<link href="<c:url value='/css/editAccount.css' />" rel="stylesheet">
<script>
	function userUpdate() {
		const form = document.updateForm;
		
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
		var heightExp = /^\d{2,3}(\.\d{1,2})?$/;
		if (heightExp.test(form.height.value) == false) {
			alert("키 형식이 올바르지 않습니다.");
			form.height.focus();
			return false;
		}
		form.submit();
	}

	function passwordChange() {
		const form = document.passwordForm;
		
		if (form.currentPassword.value == "") {
			alert("현재 비밀번호를 입력하세요.");
			form.currentPassword.focus();
			return false;
		}
		if (form.newPassword.value == "") {
			alert("새 비밀번호를 입력하세요.");
			form.newPassword.focus();
			return false;
		}
		if (form.newPassword.value != form.newPassword2.value) {
			alert("새 비밀번호가 일치하지 않습니다.");
			form.newPassword2.focus();
			return false;
		}
		form.submit();
	}

	function userDelete() {
		if (confirm("정말 탈퇴하시겠습니까?\n모든 기록이 삭제되며 복구할 수 없습니다.")) {
			document.deleteForm.submit();
		}
	}
</script>
</head>
<body>
	<div class="app">
		<div class="side">
			<div class="logo">PT<b>Manager</b></div>
			<a href="<c:url value='/main' />">홈 (대시보드)</a>
			<a href="<c:url value='/user/editAccount' />" class="on">회원 정보 수정</a>
			<div class="bottom">
				<a href="<c:url value='/user/logout' />" onclick="return confirm('정말로 로그아웃 하시겠습니까?');">로그아웃</a>
			</div>
		</div>
	
		<div class="main">
			<div class="content">
				<div class="top">
					<h2>회원 정보 수정</h2>
					<p>내 정보를 확인하고 수정할 수 있습니다.</p>
				</div>
		
				<!-- 기본 정보 수정 -->
				<div class="panel">
					<h3>기본 정보</h3>
					<p class="desc">아이디와 역할은 변경할 수 없습니다.</p>
		
					<c:if test="${fn:length(errorMessage) > 0}">
						<div class="msg err">${errorMessage}</div>
					</c:if>
					<c:if test="${fn:length(successMessage) > 0}">
						<div class="msg ok">${successMessage}</div>
					</c:if>
		
					<form name="updateForm" method="POST" action="<c:url value='/user/editAccount' />">
						<div class="field">
							<label>역할</label>
							<input type="text" value="${account.role == 'TRAINER' ? '트레이너' : (account.role == 'PTMEMBER' ? 'PT 회원' : '일반 회원')}" readonly />
						</div>
						<div class="field">
							<label>아이디</label>
							<input type="text" name="userId" value="${account.userId}" readonly />
						</div>
						<div class="field">
							<label>이름</label>
							<input type="text" name="name" value="${account.name}" />
						</div>
						<div class="field">
							<label>이메일</label>
							<input type="text" name="email" value="${account.email}" />
						</div>
						<div class="field">
							<label>전화번호</label>
							<input type="text" name="phone" value="${account.phone}" placeholder="010-1234-5678" />
						</div>
						<div class="field">
							<label>키 (cm)</label>
							<input type="text" name="height" value="${account.height}" />
							<div class="hint">소수점 이하 2자리까지 입력 가능</div>
						</div>
						<button type="button" class="btn p" onClick="userUpdate()">저장</button>
						<button type="button" class="btn" onclick="location.href='<c:url value='/main' />'">취소</button>
					</form>
				</div>
		
				<!-- 비밀번호 변경 -->
				<div class="panel">
					<h3>비밀번호 변경</h3>
					<p class="desc">현재 비밀번호를 확인한 뒤 새 비밀번호로 변경합니다.</p>
		
					<c:if test="${fn:length(passwordErrorMessage) > 0}">
						<div class="msg err">${passwordErrorMessage}</div>
					</c:if>
					<c:if test="${fn:length(passwordSuccessMessage) > 0}">
						<div class="msg ok">${passwordSuccessMessage}</div>
					</c:if>
		
					<form name="passwordForm" method="POST" action="<c:url value='/user/changePW' />">
						<div class="field">
							<label>현재 비밀번호</label>
							<input type="password" name="currentPassword" autocomplete="current-password" />
						</div>
						<div class="field">
							<label>새 비밀번호</label>
							<input type="password" name="newPassword" autocomplete="new-password" />
						</div>
						<div class="field">
							<label>새 비밀번호 확인</label>
							<input type="password" name="newPassword2" autocomplete="new-password" />
						</div>
						<button type="button" class="btn p" onClick="passwordChange()">비밀번호 변경</button>
					</form>
				</div>
		
				<!-- 회원 탈퇴 -->
				<div class="panel warn">
					<h3>회원 탈퇴</h3>
					<p class="desc">탈퇴하면 계정과 모든 기록이 삭제되며 복구할 수 없습니다.</p>
					<form name="deleteForm" method="POST" action="<c:url value='/user/delete' />">
						<input type="hidden" name="userId" value="${account.userId}">
						<button type="button" class="btn danger" onclick="if(confirm('정말로 탈퇴하시겠습니까?')) {document.deleteForm.submit();}">회원 탈퇴</button>
					</form>
				</div>
			</div>
		</div>
	</div>
</body>
</html>