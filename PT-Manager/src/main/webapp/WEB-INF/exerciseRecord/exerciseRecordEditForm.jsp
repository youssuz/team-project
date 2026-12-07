<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt"%>
<c:set var="activeMenu" value="exerciseRecord" scope="request" />
<%-- 처음 열면 DB 값, 수정 실패해서 돌아오면 사용자가 입력했던 값(param) 보여줌 --%>
<fmt:formatDate var="savedDate" value="${exerciseRecord.exerciseDate}" pattern="yyyy-MM-dd" />
<c:set var="recordId" value="${updateFailed ? param.recordId : exerciseRecord.exerciseRecordId}" />
<!doctype html>
<html lang="ko">
<head>
	<meta charset="utf-8">
	<meta name="viewport" content="width=device-width, initial-scale=1">
	<title>운동 기록 수정</title>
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
				<h2 class="fw-bold mb-1">운동 기록 수정</h2>
				<p class="mb-0 text-muted">기록 내용을 고친 뒤 저장하세요.</p>
			</div>

			<c:if test="${updateFailed}">
				<div class="alert alert-danger">수정하지 못했습니다. <c:out value="${exception.message}" /></div>
			</c:if>

			<div class="card shadow-sm border-0 rounded-4" style="max-width: 640px;">
				<div class="card-body p-4">
					<form method="post" action="<c:url value='/exerciseRecord/update' />">
						<input type="hidden" name="recordId" value="<c:out value='${recordId}' />">
						<div class="mb-3">
							<label for="exerciseDate" class="form-label fw-bold">운동 날짜</label>
							<input type="date" id="exerciseDate" name="exerciseDate" class="form-control" required
								value="<c:out value='${updateFailed ? param.exerciseDate : savedDate}' />">
						</div>
						<div class="mb-3">
							<label class="form-label fw-bold">수행한 루틴</label>
							<%-- 루틴은 수정 X --%>
							<p class="form-control-plaintext mb-0">
								<c:choose>
									<c:when test="${empty exerciseRecord.routineType}">선택 안 함</c:when>
									<c:otherwise><c:out value="${exerciseRecord.routineName}" default="(삭제된 루틴)" /></c:otherwise>
								</c:choose>
							</p>
							<div class="form-text">루틴은 수정할 수 없습니다. 다른 루틴으로 하려면 기록을 새로 등록하세요.</div>
						</div>
						<div class="mb-3">
							<label for="duration" class="form-label fw-bold">운동 시간 (분)</label>
							<input type="number" id="duration" name="duration" class="form-control" min="1" max="1440"
								value="<c:out value='${updateFailed ? param.duration : exerciseRecord.duration}' />">
						</div>
						<div class="mb-3">
							<label for="amount" class="form-label fw-bold">운동량</label>
							<input type="text" id="amount" name="amount" class="form-control" maxlength="100"
								value="<c:out value='${updateFailed ? param.amount : exerciseRecord.amount}' />">
						</div>
						<div class="mb-4">
							<label for="memo" class="form-label fw-bold">메모</label>
							<textarea id="memo" name="memo" class="form-control" rows="4" maxlength="500"><c:out value="${updateFailed ? param.memo : exerciseRecord.memo}" /></textarea>
						</div>
						<div class="d-flex gap-2">
							<button type="submit" class="btn btn-dark px-4">저장</button>
							<a href="<c:url value='/exerciseRecord/detail?recordId=${recordId}' />" class="btn btn-outline-secondary">취소</a>
						</div>
					</form>
				</div>
			</div>
		</main>
	</div>
	<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>
