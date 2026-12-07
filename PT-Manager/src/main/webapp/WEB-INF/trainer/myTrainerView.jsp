<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>내 트레이너 정보 | PT Manager</title>
    <style>
        * { box-sizing: border-box; margin: 0; font-family: 'Pretendard', -apple-system, 'Noto Sans KR', sans-serif; }
        body { background: #f8f9fa; }
    </style>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <div class="d-flex app-shell">
    	<%-- PT 회원 전용 사이드바 포함 --%>
        <%@ include file="/WEB-INF/comm/ptMemberSidebar.jspf" %>

        <main class="flex-grow-1 p-4 bg-light">
            <div class="container" style="max-width: 800px;">
                <header class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                    <p class="small fw-bold text-primary mb-1">MY TRAINER</p>
                    <h1 class="h3 fw-bold mb-1">내 담당 트레이너</h1>
                    <p class="text-muted mb-0">배정된 담당 트레이너의 경력과 소개, 연락처를 확인할 수 있습니다.</p>
                </header>

                <c:choose>
                    <c:when test="${not empty trainer}">
                        <!-- 트레이너 프로필 메인 카드 -->
                        <section class="card border-0 rounded-4 shadow-sm mb-4">
                            <div class="card-body p-4">
                                <div class="d-flex align-items-center justify-content-between border-bottom pb-3 mb-4">
                                    <div>
                                        <span class="badge bg-primary-subtle text-primary mb-2">전담 트레이너</span>
                                        <h2 class="h4 fw-bold mb-0"><c:out value="${trainer.name}" /> 트레이너</h2>
                                    </div>
                                    <div class="text-end">
                                        <span class="badge bg-dark fs-6 px-3 py-2">경력 ${trainer.careerYear}년</span>
                                    </div>
                                </div>

                                <!-- 연락처 정보 -->
                                <div class="row g-3 mb-4">
                                    <div class="col-md-6">
                                        <div class="p-3 rounded-3 bg-light">
                                            <div class="small text-muted mb-1">연락처 (전화번호)</div>
                                            <div class="fw-semibold"><c:out value="${not empty trainer.phone ? trainer.phone : '등록된 번호 없음'}" /></div>
                                        </div>
                                    </div>
                                    <div class="col-md-6">
                                        <div class="p-3 rounded-3 bg-light">
                                            <div class="small text-muted mb-1">이메일</div>
                                            <div class="fw-semibold"><c:out value="${not empty trainer.email ? trainer.email : '등록된 이메일 없음'}" /></div>
                                        </div>
                                    </div>
                                </div>

                                <!-- 자기소개 (줄바꿈 유지 출력) -->
                                <div>
                                    <h3 class="h6 fw-bold text-secondary mb-2">트레이너 소개 및 전문 분야</h3>
                                    <div class="p-3 rounded-3 bg-light" style="min-height: 150px; white-space: pre-wrap; line-height: 1.6;"><c:choose><c:when test="${not empty trainer.introduction}"><c:out value="${trainer.introduction}" /></c:when><c:otherwise><span class="text-muted">아직 작성된 자기소개가 없습니다.</span></c:otherwise></c:choose></div>
                                </div>
                            </div>
                        </section>
                    </c:when>

                    <c:otherwise>
                        <div class="card border-0 rounded-4 shadow-sm p-5 text-center">
                            <p class="text-muted mb-0">현재 배정된 담당 트레이너 정보를 찾을 수 없습니다.</p>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </main>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>
</html>
