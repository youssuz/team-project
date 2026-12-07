<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<c:set var="activeMenu" value="dietRecord" scope="request" />
<%-- 처음 열면 DB 값, 수정 실패해서 돌아오면 사용자가 입력했던 값(param) 보여줌 --%>
<fmt:formatDate var="savedDate" value="${dietRecord.mealDate}" pattern="yyyy-MM-dd" />
<fmt:formatDate var="savedTime" value="${dietRecord.eatTime}" pattern="HH:mm" />
<c:set var="recordId" value="${updateFailed ? param.recordId : dietRecord.dietRecordId}" />
<!doctype html>
<html lang="ko">
<head>
	<meta charset="utf-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>식단 기록 수정</title>
	<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet"
		integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
	<style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>
<body>
	<div class="d-flex min-vh-100">
		<c:choose>
    		<c:when test="${sessionScope.role eq 'TRAINER'}">
		        <%@ include file="/WEB-INF/comm/trainerSidebar.jspf" %>
		    </c:when>
		    <c:when test="${sessionScope.role eq 'PTMEMBER'}">
		        <%@ include file="/WEB-INF/comm/ptMemberSidebar.jspf" %>
		    </c:when>
		    <c:otherwise>
		        <%@ include file="/WEB-INF/comm/memberSidebar.jspf" %> 
		    </c:otherwise>
		</c:choose>

		<main class="flex-grow-1 p-4 overflow-auto bg-light">
			<div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
				<h2 class="fw-bold mb-1">식단 기록 수정</h2>
				<p class="mb-0 text-muted">기록 내용을 고친 뒤 저장하세요.</p>
			</div>

			<c:if test="${updateFailed}">
				<div class="alert alert-danger">수정하지 못했습니다. <c:out value="${exception.message}" /></div>
			</c:if>

			<div class="card shadow-sm border-0 rounded-4" style="max-width: 640px;">
				<div class="card-body p-4">
					<form method="post" action="<c:url value='/dietRecord/update' />">
						<input type="hidden" name="recordId" value="<c:out value='${recordId}' />">
						<div class="row g-3 mb-3">
							<div class="col-sm-6">
								<label for="mealDate" class="form-label fw-bold">식사 날짜</label>
								<input type="date" id="mealDate" name="mealDate" class="form-control" required
									value="<c:out value='${updateFailed ? param.mealDate : savedDate}' />">
							</div>
							<div class="col-sm-6">
								<label for="eatTime" class="form-label fw-bold">식사 시간</label>
								<input type="time" id="eatTime" name="eatTime" class="form-control" required
									value="<c:out value='${updateFailed ? param.eatTime : savedTime}' />">
							</div>
						</div>
						<div class="mb-3">
							<label for="foodName" class="form-label fw-bold">음식 이름</label>
							<input type="text" id="foodName" name="foodName" class="form-control" required maxlength="100"
								value="<c:out value='${updateFailed ? param.foodName : dietRecord.foodName}' />">
						</div>
						<div class="mb-3">
							<label for="amount" class="form-label fw-bold">섭취량</label>
							<input type="number" id="amount" name="amount" class="form-control" min="0" max="99999" step="0.1"
								value="<c:out value='${updateFailed ? param.amount : dietRecord.amount}' />">
						</div>
						<div class="mb-4">
							<label for="memo" class="form-label fw-bold">메모</label>
							<textarea id="memo" name="memo" class="form-control" rows="4" maxlength="500"><c:out value="${updateFailed ? param.memo : dietRecord.memo}" /></textarea>
						</div>
						<div class="d-flex gap-2">
							<button type="submit" class="btn btn-dark px-4">저장</button>
							<a href="<c:url value='/dietRecord/detail?recordId=${recordId}' />" class="btn btn-outline-secondary">취소</a>
						</div>
					</form>
				</div>
			</div>
		</main>
	</div>
	<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>