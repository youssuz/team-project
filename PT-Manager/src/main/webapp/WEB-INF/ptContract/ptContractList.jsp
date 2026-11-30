<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<!doctype html>
<html lang="ko">
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>담당 회원 목록 | PT 관리 시스템</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>body{font-family:system-ui,'Malgun Gothic',sans-serif}main{min-width:0}.detail-note{white-space:pre-wrap}.member-panel{position:sticky;top:24px}.table th{white-space:nowrap}@media(max-width:767px){.app-shell{display:block!important}.app-shell>aside{width:100%!important;min-height:auto!important}.member-panel{position:static}}</style>
</head>
<body>
    <div class="d-flex app-shell">
        		<c:choose>
		    <c:when test="${sessionScope.role eq 'MEMBER'}">
        			<%@ include file="/WEB-INF/comm/memberSidebar.jspf" %>
		    </c:when>
		    <c:when test="${sessionScope.role eq 'TRAINER'}">
        			<%@ include file="/WEB-INF/comm/trainerSidebar.jspf" %>
		    </c:when>
		    <c:when test="${sessionScope.role eq 'PTMEMBER'}">
        			<%@ include file="/WEB-INF/comm/ptMemberSidebar.jspf" %>
		    </c:when>
		</c:choose>
		<main class="flex-grow-1 p-4 bg-light">
            <header class="bg-white rounded-4 shadow-sm p-4 mb-4">
                <div class="d-flex flex-wrap align-items-center justify-content-between gap-3">
                    <div>
                        <h1 class="h2 fw-bold">담당 회원 목록</h1>
                        <p class="text-muted mb-0">담당 PT 회원의 계약과 기록을 확인하세요.</p>
                    </div>
                    <a href="<c:url value='/membershipForm' />" class="btn btn-primary">+ 담당 회원 등록</a>
                </div>
            </header>
            
            <div class="row g-4">
                <div class="col-xl-8"><section class="card border-0 rounded-4 shadow-sm mb-3">
                <div class="card-body p-4">
                    <form action="<c:url value='/membershipList' />" method="get" class="d-flex gap-2 mb-4">
                        <label for="keyword" class="visually-hidden">회원 이름</label>
                        <input type="search" id="keyword" name="keyword" class="form-control" placeholder="회원 이름 검색" value="<c:out value='${keyword}' />">
                        <button class="btn btn-primary text-nowrap" type="submit">검색</button>
                    </form><div class="table-responsive">
                    <table class="table align-middle">
                        <thead class="table-light">
                       		<tr><th>회원 이름</th><th>연락처</th><th>PT 요일</th><th>시간</th><th>상태</th></tr></thead>
                        <tbody>
                  			<c:forEach var="contract" items="${contractList}">
						        <tr>
						            <td>
						                <button type="button"
						                        class="btn btn-link p-0 text-decoration-none fw-semibold"
						                        data-panel="member-${contract.ptContractId}"
						                        aria-controls="member-${contract.ptContractId}"
						                        aria-expanded="false">
						                    <c:out value="${contract.mName}" />
						                </button>
						            </td>
						            <td><c:out value="${contract.mPhone}" /></td>
						            <td><c:out value="${contract.dayOfTheWeek}" default="—"/></td>
						            <td><c:out value="${contract.trainingTime}" default="—"/></td>
						            <td><c:out value="${contract.status}" /></td>
						        </tr>
						    </c:forEach>
                    		</tbody>
                    </table></div>
                    <p class="small text-muted mb-0">회원 이름을 누르면 오른쪽에 기본 정보가 표시됩니다.</p>
                </div>
            </section></div>
                <div class="col-xl-4"><div class="member-panel"><section class="card border-0 rounded-4 shadow-sm mb-3">
                <div class="card-body p-4">
                    <p id="panelEmpty" class="text-muted mb-0">목록에서 회원을 선택하세요.</p>
                    <c:forEach var="contract" items="${contractList}">
                    <section id="member-${contract.ptContractId}" data-member-panel hidden>
                        <h2 class="h5 fw-bold"><c:out value="${contract.mName}" /></h2>
                        <p class="text-muted"><c:out value="${contract.mPhone}" /></p>
                        <dl><dt>담당 트레이너</dt><dd><c:out value="${contract.tName}" /></dd>
                        <dt>PT 일정</dt><dd><c:out value="${contract.dayOfTheWeek} ${contract.trainingTime}" /></dd>
                        <dt>상태</dt>
                        <dd>
                        		<c:choose>
                                 <c:when test="${contract.status eq 'ACTIVE'}">활성화</c:when>
                                 <c:otherwise><span class="text-muted">비활성</span></c:otherwise>
                             </c:choose>
                     	</dd></dl>
                        <a class="btn btn-primary w-100 mb-3" href="membershipView.html?personalTrainingId=201">회원 상세보기</a>
                        <h3 class="h6">회원 기록 열람</h3>
                        <div class="d-grid gap-2">
                            <button class="btn btn-outline-secondary" type="button" disabled>식단 기록</button>
                            <button class="btn btn-outline-secondary" type="button" disabled>운동 기록</button>
                            <button class="btn btn-outline-secondary" type="button" disabled>신체 변화 기록</button>
                        </div>
                        <p class="small text-muted mt-2 mb-0">기록 버튼은 각 서비스 연결 후 활성화됩니다.</p>
                    </section>
                    </c:forEach>
                </div>
            </section></div></div>
            </div>
        </main>
    </div>
<script>
document.querySelectorAll('[data-panel]').forEach(button => {
    button.addEventListener('click', () => {
        document.querySelectorAll('[data-member-panel]').forEach(panel => panel.hidden = true);
        const empty = document.getElementById('panelEmpty');
        if (empty) empty.hidden = true;
        const panel = document.getElementById(button.dataset.panel);
        if (panel) panel.hidden = false;
        document.querySelectorAll('[data-panel]').forEach(b => b.setAttribute('aria-expanded', String(b === button)));
    });
});
</script>
</body>
</html>
