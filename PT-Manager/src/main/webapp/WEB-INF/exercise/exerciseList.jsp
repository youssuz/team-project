<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html lang="ko">

<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>운동 목록 조회</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet" integrity="sha384-sRIl4kxILFvY47J16cr9ZwB07vP4J8+LH7qKQnuqkuIAvNWLzeN8tE5YBujZqJLB" crossorigin="anonymous">
    <style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>

<body>
    <div class="d-flex flex-column flex-md-row min-vh-100">
		<c:choose>
		    <c:when test="${userRole eq 'MEMBER'}">
        			<%@ include file="/WEB-INF/comm/memberSidebar.jspf" %>
		    </c:when>
		    <c:when test="${userRole eq 'TRAINER'}">
        			<%@ include file="/WEB-INF/comm/trainerSidebar.jspf" %>
		    </c:when>
		    <c:when test="${userRole eq 'PTMEMBER'}">
        			<%@ include file="/WEB-INF/comm/ptMemberSidebar.jspf" %>
		    </c:when>
		</c:choose>

        <main class="flex-grow-1 p-4 overflow-auto bg-light" style="min-width: 0;">
            <header class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                <div class="d-flex flex-wrap justify-content-between align-items-center gap-3">
                    <div>
                        <p class="small fw-bold text-primary mb-2">EXERCISE MANAGEMENT</p>
                        <h1 class="h2 fw-bold">운동 종목 조회</h1>
                        <p class="mb-0 text-muted">운동 종목에 관한 정보를 확인하세요.</p>
                    </div>
                </div>
            </header>

            <div class="card border-0 shadow-sm rounded-3 mt-4">
			    <div class="card-body p-4">
			        <div class="list-group list-group-flush">
			            <c:forEach var="exercise" items="${exerciseList}">
			                <div id="exercise-${exercise.exerciseId}" class="list-group-item py-3">
			                    <div class="d-flex align-items-center flex-wrap gap-2 mb-1">
			                        <span class="fs-5 fw-bold">
			                            <c:out value="${exercise.exerciseName}"/>
			                        </span>
			                        <c:if test="${not empty exercise.bodyPartList}">
                                    		<c:forEach var="part" items="${exercise.bodyPartList}">
                                         	<span class="badge bg-primary-subtle text-primary-emphasis fw-normal"><c:out value="${part}" /></span>
                                    		</c:forEach>
			                        </c:if>
			                    </div>
			                    <div class="text-secondary lh-base">
			                        <c:out value="${exercise.description}"/>
			                    </div>
			                </div>
			            </c:forEach>
			
			            <c:if test="${empty exerciseList}">
			                <div class="text-center text-secondary py-5">등록된 운동이 없습니다.</div>
			            </c:if>
			        </div>
			    </div>
			</div>
        </main>
    </div>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js" integrity="sha384-FKyoEForCGlyvwx9Hj09JcYn3nv7wiPVlz7YYwJrWVcXK/BmnVDxM+D2scQbITxI" crossorigin="anonymous"></script>
</body>