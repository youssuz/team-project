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
    <style>
    	*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
    </style>
</head>
<body>
    <div class="d-flex app-shell">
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
		<main class="flex-grow-1 p-4 bg-light" style="min-width: 0;">
            <header class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                <div class="d-flex flex-wrap align-items-center justify-content-between gap-3">
                    <div>
                    		<p class="small fw-bold text-primary mb-2">MEBERSHIP MANAGEMENT</p>
                        <h1 class="h2 fw-bold">담당 회원 목록</h1>
                        <p class="text-muted">담당 PT 회원의 계약과 기록을 확인하세요.</p>
                    </div>
                    <a href="<c:url value='/ptContract/create' />" class="btn btn-primary">+ 담당 회원 등록</a>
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
                    <section id="member-${contract.ptContractId}" data-member-panel="true" hidden="hidden">
                    		<div class="d-flex justify-content-between align-items-start">
	                    		<div>
		                        <h2 class="h5 fw-bold"><c:out value="${contract.mName}" /></h2>
		                        <p class="text-muted"><c:out value="${contract.mPhone}" /></p>
	                        </div>
	                        <div class="dropdown">
						        <button class="btn border-0 fs-4 py-0"
						                type="button"
						                data-bs-toggle="dropdown"
						                aria-expanded="false"
						                aria-label="계약 관리">
						            ⋮
						        </button>
						        <ul class="dropdown-menu dropdown-menu-end shadow-sm">
						            <li>
								        <c:url var="modifyUrl" value="/ptContract/update">
				                        		<c:param name="ptContractId" value="${contract.ptContractId}" />
				                        </c:url>
								        <a href="<c:out value='${modifyUrl}' />"
								           class="dropdown-item">계약 수정</a>
						            </li>
						            <li><hr class="dropdown-divider"></li>
						            <li>
						            		<form method="post" action="<c:url value='/ptContract/delete' />"  
							                  onsubmit="return confirm('${contract.mName}님과의 계약을 삭제하시겠습니까?');">
							                <input type="hidden" name="ptContractId" value="${contract.ptContractId}">
							                <button type="submit" class="dropdown-item text-danger">계약 삭제</button>
							            </form>
						            </li>
						        </ul>
						    </div>
					    </div>
					    <dl>
	                        <dt>PT 일정</dt><dd>
	                        		<c:out value="${contract.dayOfTheWeek}"/>
	                        		<c:out value="${contract.trainingTime}" default="—" /></dd>
	                        <dt>상태</dt>
	                        <dd>
	                       		<c:choose>
	                                <c:when test="${contract.status eq 'ACTIVE'}">
	                                	<span class="badge text-bg-primary">진행 중</span>
	                               	</c:when>
	                                <c:otherwise><span class="badge text-bg-secondary">만료</span></c:otherwise>
	                        		</c:choose>	
	                     	</dd>
	                     	<dt>메모</dt><dd><c:out value="${contract.note}" default="—"/></dd>
                     	</dl>
                        
                        <section class="border-top mt-4 pt-3" aria-labelledby="member-records-title">
	                        <h3 id="member-records-title" class="h6 fw-semibold mb-3">회원 기록 열람</h3>
	                        <c:url var="dietRecordUrl" value="/dietRecord/list">
	                        		<c:param name="memberId" value="${contract.memberId}"/>
                        		</c:url>
                        		<c:url var="exerciseRecordUrl" value="/exerciseRecord/list">
	                        		<c:param name="memberId" value="${contract.memberId}"/>
                        		</c:url>
                        		<c:url var="bodyRecordUrl" value="/bodyRecord/list">
	                        		<c:param name="memberId" value="${contract.memberId}"/>
                        		</c:url>
	                        <div class="d-grid gap-2">
	                            <a href="<c:out value='${dietRecordUrl}'/>" class="btn btn-outline-secondary">식단 기록</a>
	                            <a href="<c:out value='${exerciseRecordUrl}'/>" class="btn btn-outline-secondary">운동 기록</a>
	                            <a href="<c:out value='${bodyRecordUrl}'/>" class="btn btn-outline-secondary">신체 변화 기록</a>
	                        </div>
                      	</section>
                    </section>
                    </c:forEach>
                </div>
            </section></div></div>
            </div>
        </main>
    </div>
<script 
	src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js"
	integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" 
	crossorigin="anonymous"></script>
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
