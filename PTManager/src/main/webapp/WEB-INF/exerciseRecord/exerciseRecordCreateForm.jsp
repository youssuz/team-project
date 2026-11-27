<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="ptc" uri="jakarta.tags.core"%>
<ptc:set var="activeMenu" value="exerciseRecord" scope="request" />
<!doctype html>
<html lang="ko">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>운동 기록 추가</title>
<link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet"
	integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
</head>
<body>
	<div class="d-flex min-vh-100">
		<%@ include file="/WEB-INF/comm/sidebar.jspf" %>

		<main class="flex-grow-1 p-4 overflow-auto bg-light">
			<div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
				<h2 class="fw-bold mb-1">운동 기록 추가</h2>
				<p class="mb-0 text-muted">오늘 한 운동을 기록하세요.</p>
			</div>

			<ptc:if test="${createFailed}">
				<div class="alert alert-danger">등록하지 못했습니다. <ptc:out value="${e.message}" /></div>
			</ptc:if>

			<div class="card shadow-sm border-0 rounded-4" style="max-width: 640px;">
				<div class="card-body p-4">
					<form method="post" action="<ptc:url value='/exerciseRecord/create' />">
						<div class="mb-3">
							<label for="exerciseDate" class="form-label fw-bold">운동 날짜</label>
							<input type="date" id="exerciseDate" name="exerciseDate" class="form-control" required
								value="<ptc:out value='${createFailed ? param.exerciseDate : today}' />">
						</div>
						<div class="mb-3">
							<label for="duration" class="form-label fw-bold">운동 시간 (분)</label>
							<input type="number" id="duration" name="duration" class="form-control" min="1" max="1440"
								placeholder="예: 60" value="<ptc:out value='${param.duration}' />">
						</div>
						<div class="mb-3">
							<label for="amount" class="form-label fw-bold">운동량</label>
							<input type="text" id="amount" name="amount" class="form-control" maxlength="100"
								placeholder="예: 벤치프레스 60kg 5x5, 러닝 5km" value="<ptc:out value='${param.amount}' />">
							<div class="form-text">최대 100바이트 (한글 약 33자)</div>
						</div>
						<div class="mb-3">
							<label for="routineType" class="form-label fw-bold">수행한 루틴</label>
							<select id="routineType" name="routineType" class="form-select">
								<option value="">선택 안 함</option>
								<ptc:forEach var="rt" items="${routineList}">
									<%-- routineId가 숫자라서 += ''로 문자열 만들어서 param이랑 비교 --%>
									<option value="${rt.routineId}" ${createFailed and param.routineType eq (rt.routineId += '') ? 'selected' : ''}><ptc:out value="${rt.routineName}" default="(이름 없는 루틴)" /></option>
								</ptc:forEach>
							</select>
							<ptc:if test="${empty routineList}">
								<div class="form-text">선택할 수 있는 루틴이 없습니다. 루틴을 배정받으면 여기에 나타납니다.</div>
							</ptc:if>
						</div>
						<div class="mb-4">
							<label for="memo" class="form-label fw-bold">메모</label>
							<textarea id="memo" name="memo" class="form-control" rows="4" maxlength="500"><ptc:out value="${param.memo}" /></textarea>
							<div class="form-text">최대 500바이트 (한글 약 166자)</div>
						</div>
						<div class="d-flex gap-2">
							<button type="submit" class="btn btn-dark px-4">등록</button>
							<a href="<ptc:url value='/exerciseRecord/list' />" class="btn btn-outline-secondary">취소</a>
						</div>
					</form>
				</div>
			</div>
		</main>
	</div>
</body>
</html>
