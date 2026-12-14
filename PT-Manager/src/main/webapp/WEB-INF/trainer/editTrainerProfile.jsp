<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!DOCTYPE html>
<html>
<head>
	<meta charset="UTF-8">
	<title>트레이너 프로필 수정</title>
	<style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
	<link href="<c:url value='/css/editAccount.css' />" rel="stylesheet">
	<link href="<c:url value='/css/trainerProfile.css' />" rel="stylesheet">
	<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet">
	<script>
		function profileUpdate() {
			const form = document.profileForm;

			if (form.careerYear.value == "") {
				alert("경력(년)을 입력하세요.");
				form.careerYear.focus();
				return false;
			}
			var careerExp = /^\d{1,2}$/;
			if (careerExp.test(form.careerYear.value) == false) {
				alert("경력은 0~99 사이의 정수로 입력하세요.");
				form.careerYear.focus();
				return false;
			}
			if (form.introduction.value.length > 1000) {
				alert("자기소개는 1000자 이하로 입력하세요.");
				form.introduction.focus();
				return false;
			}
			form.submit();
		}

		function countIntro() {
			document.getElementById("introCount").innerText = document.profileForm.introduction.value.length;
		}
		window.onload = countIntro;
	</script>
</head>
<body>
	<c:set var="rawUri" value="${not empty requestScope['jakarta.servlet.forward.request_uri']
                          ? requestScope['jakarta.servlet.forward.request_uri']
                          : pageContext.request.requestURI}" />
	<%-- contextPath를 제외한 경로 --%>
	<c:set var="uri" value="${fn:substringAfter(rawUri, pageContext.request.contextPath)}" />
	<div class="app">
		<div class="d-flex flex-column flex-shrink-0 p-3 text-bg-dark" style="width:280px; position: sticky; top: 0; height: 100vh;">
			<c:choose>
				<c:when test="${sessionScope.role eq 'TRAINER'}">
					<c:set var="homeUrl" value="/main/trainerMain" />
				</c:when>
				<c:when test="${sessionScope.role eq 'PTMEMBER'}">
					<c:set var="homeUrl" value="/main/ptMemberMain" />
				</c:when>
				<c:otherwise>
					<c:set var="homeUrl" value="/main/memberMain" />
				</c:otherwise>
			</c:choose>
			<a href="<c:url value='${homeUrl}' />" class="mb-1 text-white text-decoration-none">
				<span class="fs-4 fw-bold">PT 
					<span class="fw-bold text-primary">Manager</span>
				</span>
			</a>
			<hr>
			<ul class="nav nav-pills flex-column mb-auto">
				<li><a href="<c:url value='${homeUrl}' />" class="nav-link ${fn:startsWith(uri, '/main/mainHome') ? 'active' : 'text-white'}">홈 (대시보드)</a></li>
				<li><a href="<c:url value='/user/editAccount' />" class="nav-link ${fn:startsWith(uri, '/user/editAccount') ? 'active' : 'text-white'}">회원 정보 수정</a></li>
				<li><a href="<c:url value='/trainer/editProfile' />" class="nav-link ${fn:startsWith(uri, '/trainer/editProfile') ? 'active' : 'text-white'}">내 트레이너 프로필 수정</a></li>
			</ul>
			<div>
				<a href="<c:url value='/user/logout' />" onclick="return confirm('정말로 로그아웃 하시겠습니까?');" class="btn btn-outline-light btn-sm w-100">로그아웃</a>
			</div>
		</div>

		<div class="main">
			<div class="content">
				<div class="top">
					<h2>내 트레이너 프로필</h2>
					<p>여기에 작성한 내용은 담당 PT 회원에게 보여집니다.</p>
				</div>

				<div class="panel">
					<h3>프로필 정보</h3>
					<p class="desc">이름은 회원 정보 수정에서 변경할 수 있습니다.</p>

					<c:if test="${fn:length(errorMessage) > 0}">
						<div class="msg err">${errorMessage}</div>
					</c:if>
					<c:if test="${fn:length(successMessage) > 0}">
						<div class="msg ok">${successMessage}</div>
					</c:if>

					<form name="profileForm" method="POST" action="<c:url value='/trainer/editProfile' />">
						<div class="field">
							<label>이름</label>
							<input type="text" value="<c:out value='${trainer.name}' />" readonly />
						</div>
						<div class="field">
							<label>경력 (년)</label>
							<input type="text" name="careerYear" value="<c:out value='${trainer.careerYear}' />" placeholder="예: 5" />
						</div>
						<div class="field">
							<label>자기소개</label>
							<textarea name="introduction" maxlength="1000" oninput="countIntro()" placeholder="전문 분야, 지도 방식, 자격 사항 등을 자유롭게 소개해 주세요."><c:out value="${trainer.introduction}" /></textarea>
							<div class="hint text-end"><span id="introCount">0</span> / 1000</div>
						</div>
						<button type="button" class="btn p" onClick="profileUpdate()">저장</button>
						<button type="button" class="btn" onclick="location.href='<c:url value='/main/trainerMain' />'">취소</button>
					</form>
				</div>
			</div>
		</div>
	</div>
	<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>
