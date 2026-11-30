<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!-- 
	신체 기록 목록 조회
	request 속성
    - bodyRecordList : List<BodyRecordDTO>   (측정일 내림차순 → 0번이 최신)
    - startDate, endDate : java.sql.Date      (조회 조건, 없으면 null)
    - weeklyStats    : List<WeeklyBodyStatDTO> (선택, BodyRecordManager#findWeeklyStats 결과)
 -->
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>신체 변화 기록</title>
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
            <li><a href="${ctx}/bodyRecord/list" class="nav-link active" aria-current="page">신체 변화 기록</a></li>
            <li><a href="${ctx}/routine/recommend" class="nav-link text-white">루틴 추천</a></li>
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

        <div class="p-4 mb-4 rounded-4 bg-white shadow-sm d-flex justify-content-between align-items-center">
            <div>
                <h2 class="fw-bold mb-1">신체 변화 기록</h2>
                <p class="mb-0 text-muted">체중, 골격근량, 체지방률을 날짜별로 기록하고 변화를 확인하세요.</p>
            </div>
            <a href="${ctx}/bodyRecord/register" class="btn btn-dark rounded-pill px-4 fw-bold">+ 기록 등록</a>
        </div>

        <!-- 요약 카드: 최근 기록 / 직전 대비 변화 -->
        <c:if test="${not empty bodyRecordList}">
            <c:set var="latest" value="${bodyRecordList[0]}" />
            <div class="row g-4 mb-4">
                <div class="col-md-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <small class="text-muted">최근 체중 (${latest.measureDate})</small>
                            <p class="fs-3 fw-bold mb-0">
                                <c:out value="${empty latest.weight ? '-' : latest.weight}" /><span class="fs-6 text-muted"> kg</span>
                            </p>
                            <c:if test="${bodyRecordList.size() > 1 and not empty latest.weight and not empty bodyRecordList[1].weight}">
                                <c:set var="diff" value="${latest.weight - bodyRecordList[1].weight}" />
                                <small class="${diff le 0 ? 'text-primary' : 'text-danger'} fw-bold">
                                    직전 대비 <fmt:formatNumber value="${diff}" pattern="+0.0;-0.0" /> kg
                                </small>
                            </c:if>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <small class="text-muted">최근 골격근량</small>
                            <p class="fs-3 fw-bold mb-0 text-success">
                                <c:out value="${empty latest.muscleMass ? '-' : latest.muscleMass}" /><span class="fs-6 text-muted"> kg</span>
                            </p>
                        </div>
                    </div>
                </div>
                <div class="col-md-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <small class="text-muted">최근 체지방률</small>
                            <p class="fs-3 fw-bold mb-0 text-danger">
                                <c:out value="${empty latest.bodyFatRate ? '-' : latest.bodyFatRate}" /><span class="fs-6 text-muted"> %</span>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>

        <div class="row g-4">
            <!-- 기록 목록 -->
            <div class="${empty weeklyStats ? 'col-12' : 'col-lg-7'}">
                <div class="card shadow-sm border-0 rounded-4 h-100">
                    <div class="card-body p-4">
                        <h4 class="card-title fw-bold mb-3">측정 기록</h4>

                        <!-- 기간 조회 -->
                        <form method="get" action="${ctx}/bodyRecord/list" class="row g-2 align-items-end mb-3">
                            <div class="col-sm-4">
                                <label for="startDate" class="form-label small text-muted mb-1">시작일</label>
                                <input type="date" id="startDate" name="startDate" class="form-control form-control-sm" value="${startDate}">
                            </div>
                            <div class="col-sm-4">
                                <label for="endDate" class="form-label small text-muted mb-1">종료일</label>
                                <input type="date" id="endDate" name="endDate" class="form-control form-control-sm" value="${endDate}">
                            </div>
                            <div class="col-sm-4 d-flex gap-2">
                                <button type="submit" class="btn btn-outline-dark btn-sm flex-grow-1">조회</button>
                                <a href="${ctx}/bodyRecord/list" class="btn btn-outline-secondary btn-sm">전체</a>
                            </div>
                        </form>

                        <c:choose>
                            <c:when test="${empty bodyRecordList}">
                                <div class="text-center text-muted py-5">
                                    <p class="mb-3">등록된 신체 기록이 없습니다.</p>
                                    <a href="${ctx}/bodyRecord/register" class="btn btn-outline-dark btn-sm rounded-pill px-3">첫 기록 등록하기</a>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="table-responsive">
                                    <table class="table table-hover align-middle mb-0">
                                        <thead class="table-light">
                                            <tr>
                                                <th>측정일</th>
                                                <th class="text-end">체중 (kg)</th>
                                                <th class="text-end">골격근량 (kg)</th>
                                                <th class="text-end">체지방률 (%)</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <c:forEach var="r" items="${bodyRecordList}">
                                                <tr class="row-link" onclick="location.href='${ctx}/bodyRecord/view?bodyId=${r.bodyId}'">
                                                    <td>
                                                        <a href="${ctx}/bodyRecord/view?bodyId=${r.bodyId}" class="text-dark text-decoration-none fw-semibold">${r.measureDate}</a>
                                                    </td>
                                                    <td class="text-end"><c:out value="${empty r.weight ? '-' : r.weight}" /></td>
                                                    <td class="text-end"><c:out value="${empty r.muscleMass ? '-' : r.muscleMass}" /></td>
                                                    <td class="text-end"><c:out value="${empty r.bodyFatRate ? '-' : r.bodyFatRate}" /></td>
                                                </tr>
                                            </c:forEach>
                                        </tbody>
                                    </table>
                                </div>
                                <p class="text-muted small mt-2 mb-0">총 ${bodyRecordList.size()}건 · 항목을 누르면 상세 화면으로 이동합니다.</p>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <!-- 주간별 변화 (weeklyStats가 있을 때만 표시) -->
            <c:if test="${not empty weeklyStats}">
                <div class="col-lg-5">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">주간별 변화</h5>
                            <p class="text-muted small mb-3">주 단위 평균값입니다.</p>
                            <ul class="list-group list-group-flush">
                                <c:forEach var="w" items="${weeklyStats}">
                                    <li class="list-group-item py-3">
                                        <div class="d-flex justify-content-between mb-1">
                                            <span class="fw-semibold">${w.weekStart} 주</span>
                                            <span class="badge bg-secondary">${w.recordCount}회 측정</span>
                                        </div>
                                        <div class="d-flex justify-content-between small text-muted">
                                            <span>체중 <fmt:formatNumber value="${w.avgWeight}" pattern="0.0" /></span>
                                            <span>골격근 <fmt:formatNumber value="${w.avgMuscleMass}" pattern="0.0" /></span>
                                            <span>체지방 <fmt:formatNumber value="${w.avgBodyFatRate}" pattern="0.0" />%</span>
                                        </div>
                                    </li>
                                </c:forEach>
                            </ul>
                        </div>
                    </div>
                </div>
            </c:if>
        </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>