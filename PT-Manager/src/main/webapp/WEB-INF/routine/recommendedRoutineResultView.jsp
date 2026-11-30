<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%--
	루틴 추천 결과  (POST /routine/recommend 결과)
	Controller : RecommendRoutineController
	request 속성
	- recommendResult : RecommendResultDTO  (RecommendManager#recommendRoutine 반환값)
		.periodDays, .noRecord, .bodyPartCounts(List<BodyPartCountDTO>),
		.recommendedExercises(List<ExerciseCandidateDTO>), .latestBodyRecord, .bodyNote
	- exerciseCount   : int (선택, 다시 추천 시 유지용)
	- saveFailed      : boolean   (저장 실패 후 돌아온 경우)
	- exception       : Exception (오류 메시지)
	저장 : POST /routine/recommend/save  →  routineName, note, exerciseId(여러 개, 화면 순서 = sequence)

	※ EL 속성명 주의: getEName() → ${x.EName},  getBName() → ${x.BName}  (앞 두 글자가 대문자라 그대로 사용)
--%>
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<c:set var="res" value="${recommendResult}" />
<%-- 부위별 막대 길이 계산용 최대값 --%>
<c:set var="maxCount" value="0" />
<c:forEach var="p" items="${res.bodyPartCounts}">
    <c:if test="${p.count > maxCount}"><c:set var="maxCount" value="${p.count}" /></c:if>
</c:forEach>
<jsp:useBean id="now" class="java.util.Date" />
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>추천 루틴 결과</title>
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

        <div class="p-4 mb-4 rounded-4 bg-white shadow-sm d-flex justify-content-between align-items-center">
            <div>
                <a href="${ctx}/routine/recommend" class="text-muted small text-decoration-none">&larr; 추천 조건 다시 설정</a>
                <h2 class="fw-bold mt-2 mb-1">추천 루틴 결과</h2>
                <p class="mb-0 text-muted">최근 ${res.periodDays}일 운동 기록을 분석한 결과입니다.</p>
            </div>
            <form method="post" action="${ctx}/routine/recommend" class="m-0">
                <input type="hidden" name="periodDays" value="${res.periodDays}">
                <input type="hidden" name="exerciseCount" value="${empty exerciseCount ? res.recommendedExercises.size() : exerciseCount}">
                <button type="submit" class="btn btn-outline-dark btn-sm rounded-pill px-3">다시 추천</button>
            </form>
        </div>

        <c:if test="${saveFailed}">
            <div class="alert alert-danger rounded-4" role="alert">
                루틴을 저장하지 못했습니다. <c:out value="${exception.message}" />
            </div>
        </c:if>
        <c:if test="${res.noRecord}">
            <div class="alert alert-warning rounded-4" role="alert">
                최근 ${res.periodDays}일 동안 운동 기록이 없어 <b>기본 루틴</b>을 추천했어요. 운동을 기록하면 더 정확해집니다.
            </div>
        </c:if>
        <c:if test="${not empty res.bodyNote}">
            <div class="alert alert-info rounded-4" role="alert"><c:out value="${res.bodyNote}" /></div>
        </c:if>

        <div class="row g-4">
            <!-- 추천 루틴 + 저장 -->
            <div class="col-lg-7">
                <div class="card h-100 shadow-sm border-0 rounded-4">
                    <div class="card-body p-4 d-flex flex-column">
                        <h4 class="card-title fw-bold mb-2">오늘의 추천 루틴</h4>
                        <p class="text-muted small mb-4">덜 운동한 부위, 오래 하지 않은 운동 순서로 골랐어요.</p>

                        <c:choose>
                            <c:when test="${empty res.recommendedExercises}">
                                <p class="text-muted text-center py-5 mb-0">추천할 운동 종목이 없습니다.</p>
                            </c:when>
                            <c:otherwise>
                                <form method="post" action="${ctx}/routine/recommend/save" class="d-flex flex-column flex-grow-1">
                                    <ul class="list-group list-group-flush mb-4">
                                        <c:forEach var="ex" items="${res.recommendedExercises}" varStatus="st">
                                            <li class="list-group-item d-flex justify-content-between align-items-center py-3">
                                                <div>
                                                    <span class="text-muted me-2">${st.count}</span>
                                                    <span class="fw-semibold"><c:out value="${ex.EName}" /></span>
                                                    <span class="badge text-bg-light border ms-1"><c:out value="${ex.BName}" /></span>
                                                </div>
                                                <small class="text-muted">
                                                    <c:choose>
                                                        <c:when test="${empty ex.lastDate}"><span class="text-success fw-bold">처음 해보는 운동</span></c:when>
                                                        <c:otherwise>마지막 수행 ${ex.lastDate}</c:otherwise>
                                                    </c:choose>
                                                </small>
                                                <input type="hidden" name="exerciseId" value="${ex.exerciseId}">
                                            </li>
                                        </c:forEach>
                                    </ul>

                                    <div class="mt-auto">
                                        <div class="mb-2">
                                            <label for="routineName" class="form-label small fw-semibold mb-1">루틴 이름</label>
                                            <input type="text" id="routineName" name="routineName" class="form-control" maxlength="50" required
                                                   value="추천 루틴 <fmt:formatDate value='${now}' pattern='yyyy-MM-dd' />">
                                        </div>
                                        <div class="mb-3">
                                            <label for="note" class="form-label small fw-semibold mb-1">메모 (선택)</label>
                                            <input type="text" id="note" name="note" class="form-control" maxlength="1000"
                                                   placeholder="예) 하체 보강 위주">
                                        </div>
                                        <button type="submit" class="btn btn-dark w-100 py-3 fw-bold rounded-3">이 루틴 저장하기</button>
                                    </div>
                                </form>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>

            <div class="col-lg-5">
                <div class="row g-4">
                    <!-- 부위별 수행 빈도 -->
                    <div class="col-12">
                        <div class="card shadow-sm border-0 rounded-4">
                            <div class="card-body p-4">
                                <h5 class="fw-bold mb-1">부위별 운동 빈도</h5>
                                <p class="text-muted small mb-3">최근 ${res.periodDays}일 · 적은 순</p>
                                <c:forEach var="p" items="${res.bodyPartCounts}">
                                    <div class="mb-3">
                                        <div class="d-flex justify-content-between mb-1">
                                            <small class="fw-semibold"><c:out value="${p.BName}" /></small>
                                            <small class="${p.count == 0 ? 'text-danger fw-bold' : 'text-muted'}">${p.count}회</small>
                                        </div>
                                        <div class="progress" style="height: 8px;">
                                            <div class="progress-bar ${p.count == 0 ? 'bg-danger' : 'bg-dark'}" role="progressbar"
                                                 style="width: ${maxCount == 0 ? 0 : (p.count * 100 / maxCount)}%;"></div>
                                        </div>
                                    </div>
                                </c:forEach>
                                <c:if test="${empty res.bodyPartCounts}">
                                    <p class="text-muted small mb-0">부위 정보가 없습니다.</p>
                                </c:if>
                            </div>
                        </div>
                    </div>

                    <!-- 참고: 최근 신체 기록 -->
                    <div class="col-12">
                        <div class="card shadow-sm border-0 rounded-4">
                            <div class="card-body p-4">
                                <div class="d-flex justify-content-between align-items-center mb-3">
                                    <h5 class="fw-bold mb-0">최근 신체 기록</h5>
                                    <a href="${ctx}/bodyRecord/list" class="btn btn-outline-dark btn-sm rounded-pill px-3">기록 보기</a>
                                </div>
                                <c:set var="lb" value="${res.latestBodyRecord}" />
                                <c:choose>
                                    <c:when test="${empty lb}">
                                        <p class="text-muted small mb-0">아직 신체 기록이 없습니다.</p>
                                    </c:when>
                                    <c:otherwise>
                                        <p class="text-muted small mb-2">${lb.measureDate} 측정</p>
                                        <div class="d-flex justify-content-between text-center">
                                            <div>
                                                <small class="text-muted">체중</small>
                                                <p class="fs-5 fw-bold mb-0"><c:out value="${empty lb.weight ? '-' : lb.weight}" /></p>
                                            </div>
                                            <div>
                                                <small class="text-muted">골격근량</small>
                                                <p class="fs-5 fw-bold mb-0 text-success"><c:out value="${empty lb.muscleMass ? '-' : lb.muscleMass}" /></p>
                                            </div>
                                            <div>
                                                <small class="text-muted">체지방률</small>
                                                <p class="fs-5 fw-bold mb-0 text-danger"><c:out value="${empty lb.bodyFatRate ? '-' : lb.bodyFatRate}" />%</p>
                                            </div>
                                        </div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>