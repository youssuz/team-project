<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<c:set var="activeMenu" value="dietRecord" scope="request" />
<!doctype html>
<html lang="ko">
<head>
	<meta charset="utf-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>식단 기록 상세</title>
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
				<h2 class="fw-bold mb-1"><c:out value="${dietRecord.foodName}" /></h2>
				<p class="mb-0 text-muted"><fmt:formatDate value="${dietRecord.eatTime}" pattern="yyyy년 M월 d일 HH:mm" /></p>
			</div>

			<div class="card shadow-sm border-0 rounded-4" style="max-width: 640px;">
				<div class="card-body p-4">
					<dl class="row mb-0">
						<dt class="col-sm-3 text-muted fw-normal">식사 날짜</dt>
						<dd class="col-sm-9"><fmt:formatDate value="${dietRecord.mealDate}" pattern="yyyy-MM-dd" /></dd>

						<dt class="col-sm-3 text-muted fw-normal">식사 시간</dt>
						<dd class="col-sm-9"><fmt:formatDate value="${dietRecord.eatTime}" pattern="HH:mm" /></dd>

						<dt class="col-sm-3 text-muted fw-normal">음식 이름</dt>
						<dd class="col-sm-9"><c:out value="${dietRecord.foodName}" /></dd>

						<dt class="col-sm-3 text-muted fw-normal">섭취량</dt>
						<dd class="col-sm-9"><c:choose>
								<c:when test="${empty dietRecord.amount}">-</c:when>
								<c:otherwise><fmt:formatNumber value="${dietRecord.amount}" pattern="#,##0.#" /></c:otherwise>
							</c:choose></dd>

						<dt class="col-sm-3 text-muted fw-normal">메모</dt>
						<dd class="col-sm-9" style="white-space: pre-wrap;"><c:out value="${dietRecord.memo}" default="-" /></dd>
					</dl>

					<div class="d-flex gap-2 border-top pt-3 mt-3">
						<a href="<c:url value='/dietRecord/list?memberId=${memberId}' />" class="btn btn-outline-secondary">목록</a>
						<c:if test="${empty memberId}">
						<a href="<c:url value='/dietRecord/update?recordId=${dietRecord.dietRecordId}' />"
							class="btn btn-dark">수정</a>
						<form method="post" action="<c:url value='/dietRecord/delete' />" class="ms-auto"
							onsubmit="return confirm('이 식단 기록을 삭제할까요?');">
							<input type="hidden" name="recordId" value="${dietRecord.dietRecordId}">
							<button type="submit" class="btn btn-outline-danger">삭제</button>
						</form>
						</c:if>
					</div>
				</div>
			</div>
		</main>
	</div>
	<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>