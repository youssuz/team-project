<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!--  	
	신체 기록 상세 조회
	request 속성
    - bodyRecord   : BodyRecordDTO
    - deleteFailed : boolean   (삭제 실패 후 이 화면으로 돌아온 경우)
    - exception    : Exception (오류 메시지)
-->
<c:set var="ctx" value="${pageContext.request.contextPath}" />
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>신체 기록 상세</title>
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

        <div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
            <a href="${ctx}/bodyRecord/list" class="text-muted small text-decoration-none">&larr; 신체 기록 목록</a>
            <h2 class="fw-bold mt-2 mb-1">신체 기록 상세</h2>
            <p class="mb-0 text-muted">${bodyRecord.measureDate} 측정 기록</p>
        </div>

        <c:if test="${deleteFailed}">
            <div class="alert alert-danger rounded-4" role="alert">
                삭제하지 못했습니다. <c:out value="${exception.message}" />
            </div>
        </c:if>

        <div class="row g-4">
            <div class="col-lg-8">
                <div class="card shadow-sm border-0 rounded-4">
                    <div class="card-body p-4">
                        <h4 class="card-title fw-bold mb-4">측정 정보</h4>

                        <div class="row g-3 text-center mb-4">
                            <div class="col-4">
                                <div class="p-3 rounded-4 bg-light">
                                    <small class="text-muted">체중</small>
                                    <p class="fs-3 fw-bold mb-0">
                                        <c:out value="${empty bodyRecord.weight ? '-' : bodyRecord.weight}" /><span class="fs-6 text-muted"> kg</span>
                                    </p>
                                </div>
                            </div>
                            <div class="col-4">
                                <div class="p-3 rounded-4 bg-light">
                                    <small class="text-muted">골격근량</small>
                                    <p class="fs-3 fw-bold mb-0 text-success">
                                        <c:out value="${empty bodyRecord.muscleMass ? '-' : bodyRecord.muscleMass}" /><span class="fs-6 text-muted"> kg</span>
                                    </p>
                                </div>
                            </div>
                            <div class="col-4">
                                <div class="p-3 rounded-4 bg-light">
                                    <small class="text-muted">체지방률</small>
                                    <p class="fs-3 fw-bold mb-0 text-danger">
                                        <c:out value="${empty bodyRecord.bodyFatRate ? '-' : bodyRecord.bodyFatRate}" /><span class="fs-6 text-muted"> %</span>
                                    </p>
                                </div>
                            </div>
                        </div>

                        <ul class="list-group list-group-flush">
                            <li class="list-group-item d-flex justify-content-between py-3">
                                <span class="text-muted">측정 날짜</span>
                                <span class="fw-semibold">${bodyRecord.measureDate}</span>
                            </li>
                            <li class="list-group-item d-flex justify-content-between py-3">
                                <span class="text-muted">기록 번호</span>
                                <span>#${bodyRecord.bodyId}</span>
                            </li>
                        </ul>
                    </div>
                </div>
            </div>

            <div class="col-lg-4">
                <div class="card shadow-sm border-0 rounded-4">
                    <div class="card-body p-4 d-grid gap-2">
                        <h5 class="fw-bold mb-2">기록 관리</h5>
                        <a href="${ctx}/bodyRecord/update?bodyId=${bodyRecord.bodyId}" class="btn btn-dark py-2 fw-bold rounded-3">수정</a>
                        <form method="post" action="${ctx}/bodyRecord/delete" class="d-grid" onsubmit="return confirm('이 신체 기록을 삭제할까요? 삭제하면 되돌릴 수 없습니다.');">
                            <input type="hidden" name="bodyId" value="${bodyRecord.bodyId}">
                            <button type="submit" class="btn btn-outline-danger py-2 fw-bold rounded-3">삭제</button>
                        </form>
                        <a href="${ctx}/bodyRecord/list" class="btn btn-outline-secondary py-2 rounded-3">목록으로</a>
                    </div>
                </div>
            </div>
        </div>

    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>