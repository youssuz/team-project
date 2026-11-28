<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%--
  루틴 추천 요청  (GET /routine/recommend → 이 화면, POST /routine/recommend → 결과 화면)
  Controller : RecommendRoutineController
  전송 파라미터 : periodDays (분석 기간, 일), exerciseCount (추천 운동 개수)
  기본값 : RecommendManager.DEFAULT_PERIOD_DAYS(14), DEFAULT_EXERCISE_COUNT(5)
--%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="selPeriod" value="${empty param.periodDays ? 14 : param.periodDays}" />
<c:set var="selCount" value="${empty param.exerciseCount ? 5 : param.exerciseCount}" />
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>루틴 추천</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
</head>

<body>
<div class="d-flex min-vh-100">

	<!-- 사이드바 -->
    <div class="d-flex flex-column flex-shrink-0 p-3 text-bg-dark" style="width: 280px;">
        <a href="${ctx}/" class="d-flex align-items-center mb-3 mb-md-0 me-md-auto text-white text-decoration-none">
            <span class="fs-4 fw-bold">PT Manager</span>
        </a>
        <hr>
        <ul class="nav nav-pills flex-column mb-auto">
            <li class="nav-item"><a href="${ctx}/user/main" class="nav-link text-white">홈 (대시보드)</a></li>
            <li><a href="${ctx}/exerciseRecord/list" class="nav-link text-white">운동 기록</a></li>
            <li><a href="${ctx}/dietRecord/list" class="nav-link text-white">식단 기록</a></li>
            <li><a href="${ctx}/bodyRecord/list" class="nav-link text-white">신체 변화 기록</a></li>
            <li><a href="${ctx}/routine/recommend" class="nav-link active" aria-current="page">루틴 추천</a></li>
        </ul>
        <hr>
        <div class="dropdown">
            <a href="#" class="d-flex align-items-center text-white text-decoration-none dropdown-toggle" data-bs-toggle="dropdown" aria-expanded="false">
                <strong><c:out value="${empty sessionScope.userId ? '회원' : sessionScope.userId}" /></strong>
            </a>
            <ul class="dropdown-menu dropdown-menu-dark text-small shadow">
                <li><a class="dropdown-item" href="#">프로필 설정</a></li>
                <li><hr class="dropdown-divider"></li>
                <li>
                    <form method="post" action="${ctx}/user/logout" class="m-0">
                        <button type="submit" class="dropdown-item">로그아웃</button>
                    </form>
                </li>
            </ul>
        </div>
    </div>

	<!-- 내용 -->
    <div class="flex-grow-1 p-4 overflow-auto bg-light">

        <div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
            <h2 class="fw-bold mb-1">맞춤 루틴 추천</h2>
            <p class="mb-0 text-muted">최근 운동 기록을 분석해서 덜 운동한 부위 위주로 루틴을 추천해 드려요.</p>
        </div>

        <div class="row g-4">
            <div class="col-lg-7">
                <div class="card h-100 shadow-sm border-0 rounded-4">
                    <div class="card-body p-4 d-flex flex-column">
                        <h4 class="card-title fw-bold mb-4">추천 조건 설정</h4>

                        <form method="post" action="${ctx}/routine/recommend" class="d-flex flex-column flex-grow-1">
                            <div class="mb-4">
                                <label class="form-label fw-semibold">분석 기간</label>
                                <div class="d-flex flex-wrap gap-2">
                                    <c:forEach var="d" items="7,14,30,60,90">
                                        <input type="radio" class="btn-check" name="periodDays" id="period${d}" value="${d}" ${selPeriod == d ? 'checked' : ''}>
                                        <label class="btn btn-outline-dark rounded-pill px-3" for="period${d}">최근 ${d}일</label>
                                    </c:forEach>
                                </div>
                                <div class="form-text">이 기간 동안의 운동 기록으로 부위별 수행 횟수를 계산합니다.</div>
                            </div>

                            <div class="mb-4">
                                <label for="exerciseCount" class="form-label fw-semibold">
                                    추천 운동 개수 <span class="badge bg-secondary" id="countLabel">${selCount}개</span>
                                </label>
                                <input type="range" class="form-range" id="exerciseCount" name="exerciseCount"
                                       min="1" max="10" step="1" value="${selCount}"
                                       oninput="document.getElementById('countLabel').textContent = this.value + '개'">
                                <div class="d-flex justify-content-between small text-muted"><span>1개</span><span>10개</span></div>
                            </div>

                            <button type="submit" class="btn btn-dark mt-auto py-3 fw-bold rounded-3">루틴 추천받기</button>
                        </form>
                    </div>
                </div>
            </div>

            <div class="col-lg-5">
                <div class="card shadow-sm border-0 rounded-4">
                    <div class="card-body p-4">
                        <h5 class="fw-bold mb-3">추천 방식</h5>
                        <ol class="list-group list-group-flush list-group-numbered">
                            <li class="list-group-item py-3">선택한 기간 동안 <b>부위별 운동 횟수</b>를 셉니다.</li>
                            <li class="list-group-item py-3"><b>횟수가 적은 부위</b>부터 운동을 고릅니다.</li>
                            <li class="list-group-item py-3">같은 부위에서는 <b>가장 오래 안 한 운동</b>을 먼저 추천합니다.</li>
                            <li class="list-group-item py-3">최근 <b>신체 기록</b>이 있으면 참고 안내를 덧붙입니다.</li>
                        </ol>
                        <p class="text-muted small mt-3 mb-0">운동 기록이 없으면 기본 루틴을 추천해 드려요.</p>
                    </div>
                </div>
            </div>
        </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>
