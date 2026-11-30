<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="utf-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>PTLink - PT 회원</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/css/bootstrap.min.css" rel="stylesheet">
    <style>
		*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
		body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	</style>
</head>
<body>
    <div class="d-flex min-vh-100">
        <%@ include file="/WEB-INF/comm/ptMemberSidebar.jspf" %>
        <div class="flex-grow-1 p-4 overflow-auto bg-light">
            <div class="p-4 mb-4 rounded-4 bg-white shadow-sm">
                <h2 class="fw-bold">안녕하세요, ${loginUserName} 회원님!</h2>
                <p class="mb-0 text-muted">트레이너가 배정한 루틴을 확인하고 수행하세요.</p>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">내 담당 트레이너</h5>
                            <div class=mb-3></div>
                            <p class="fs-5 fw-bold mb-1">김트레이너</p>
                            <p class="text-muted small mb-3">010-0000-0000 · 세종 보람동로 13</p>
                            <button class="btn btn-outline-dark btn-sm rounded-pill px-3">트레이너 정보</button>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">PT 이용 현황</h5>
                            <div class=mb-3></div>
                            <div class="d-flex justify-content-between text-center">
                                <div><small class="text-muted">남은 횟수</small>
                                    <p class="fs-3 fw-bold mb-0 text-primary">7회</p>
                                </div>
                                <div><small class="text-muted">만료일</small>
                                    <p class="fs-5 fw-bold mb-0 mt-2">2026-12-31</p>
                                </div>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-lg-4">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">다음 PT 수업</h5>
                            <div class=mb-3></div>
                            <p class="fs-5 fw-bold mb-1">내일(11/30) 19:00</p>
                            <p class="text-muted small mb-0">김트레이너 · 하체 집중</p>
                        </div>
                    </div>
                </div>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-7">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">오늘의 배정 루틴</h5>
                            <p class="text-muted small mb-3">김트레이너가 배정한 루틴입니다.</p>
                            <ul class="list-group list-group-flush">
                                <li class="list-group-item d-flex justify-content-between align-items-center py-3">
                                    <label class="d-flex align-items-center gap-2 mb-0">
                                        <input class="form-check-input mt-0" type="checkbox"><span>바벨 스쿼트</span></label><span class="badge bg-secondary">4세트 × 10회 · 60kg</span></li>
                                <li class="list-group-item d-flex justify-content-between align-items-center py-3">
                                    <label class="d-flex align-items-center gap-2 mb-0">
                                        <input class="form-check-input mt-0" type="checkbox"><span>레그 프레스</span></label><span class="badge bg-secondary">3세트 × 12회 · 100kg</span></li>
                                <li class="list-group-item d-flex justify-content-between align-items-center py-3">
                                    <label class="d-flex align-items-center gap-2 mb-0">
                                        <input class="form-check-input mt-0" type="checkbox"><span>런지</span></label><span class="badge bg-secondary">3세트 × 12회 · 20kg</span></li>
                            </ul>
                            <p class="text-muted small mt-3 mb-0">✔ 완료 체크한 운동은 운동 기록으로 자동 저장됩니다.</p>
                        </div>
                    </div>
                </div>
                <div class="col-lg-5">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">오늘 기록 현황</h5>
                            <div class=mb-3></div>
                            <div class="d-flex justify-content-between text-center">
                                <div><small class="text-muted">섭취 칼로리</small>
                                    <p class="fs-5 fw-bold mb-0 text-success">1,450 kcal</p>
                                </div>
                                <div><small class="text-muted">소모 칼로리</small>
                                    <p class="fs-5 fw-bold mb-0 text-danger">450 kcal</p>
                                </div>
                                <div><small class="text-muted">운동 시간</small>
                                    <p class="fs-5 fw-bold mb-0 text-primary">55분</p>
                                </div>
                            </div>
                            <div class="mt-3">
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3">운동 기록 추가</button>
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3">식단 기록 추가</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">배정받은 루틴 목록</h5>
                            <div class=mb-3></div>
                            <div class="table-responsive">
                                <table class="table align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>루틴</th>
                                            <th>배정일</th>
                                            <th></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr>
                                            <td>하체 루틴 A</td>
                                            <td>11/27</td>
                                            <td>
                                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3">상세</button>
                                            </td>
                                        </tr>
                                        <tr>
                                            <td>가슴·삼두 루틴</td>
                                            <td>11/24</td>
                                            <td>
                                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3">상세</button>
                                            </td>
                                        </tr>
                                        <tr>
                                            <td>등·이두 루틴</td>
                                            <td>11/20</td>
                                            <td>
                                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3">상세</button>
                                            </td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">신체 변화 (주간)</h5>
                            <p class="text-muted small mb-3">지난주 대비</p>
                            <div class="d-flex justify-content-between text-center">
                                <div><small class="text-muted">체중</small>
                                    <p class="fw-bold mb-0 text-danger">-0.5 kg</p>
                                </div>
                                <div><small class="text-muted">골격근량</small>
                                    <p class="fw-bold mb-0 text-primary">+0.3 kg</p>
                                </div>
                                <div><small class="text-muted">체지방률</small>
                                    <p class="fw-bold mb-0 text-danger">-0.4 %</p>
                                </div>
                            </div>
                            <div class="mt-3">
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3">신체 기록 추가</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
            <div class="row g-4 mb-4">
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">시스템 추천 루틴</h5>
                            <p class="text-muted small mb-3">참고용 추천입니다. 수행은 배정 루틴 위주로 진행됩니다.</p>
                            <div class="alert alert-warning py-2 small">최근 2주간 <b>하체</b> 수행 빈도가 낮아 하체 종목을 우선 추천합니다. (신체 정보 참고)</div>
                            <ul class="list-group list-group-flush mb-3">
                                <li class="list-group-item d-flex justify-content-between py-3"><span>스쿼트</span><span class="badge bg-secondary">4세트 × 10회 · 60kg</span></li>
                                <li class="list-group-item d-flex justify-content-between py-3"><span>레그 프레스</span><span class="badge bg-secondary">3세트 × 12회 · 100kg</span></li>
                                <li class="list-group-item d-flex justify-content-between py-3"><span>레그 컬</span><span class="badge bg-secondary">3세트 × 15회 · 30kg</span></li>
                            </ul>
                            <button class="btn btn-outline-dark btn-sm rounded-pill px-3">추천 루틴 보기</button>
                        </div>
                    </div>
                </div>
                <div class="col-lg-6">
                    <div class="card shadow-sm border-0 rounded-4 h-100">
                        <div class="card-body p-4">
                            <h5 class="fw-bold mb-1">최근 운동 기록</h5>
                            <div class=mb-3></div>
                            <div class="table-responsive">
                                <table class="table align-middle mb-0">
                                    <thead>
                                        <tr>
                                            <th>날짜</th>
                                            <th>수행 루틴</th>
                                            <th>시간</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr>
                                            <td>11/28</td>
                                            <td>가슴·삼두 루틴</td>
                                            <td>55분</td>
                                        </tr>
                                        <tr>
                                            <td>11/26</td>
                                            <td>등·이두 루틴</td>
                                            <td>60분</td>
                                        </tr>
                                        <tr>
                                            <td>11/24</td>
                                            <td>어깨 루틴</td>
                                            <td>45분</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                            <div class="mt-3">
                                <button class="btn btn-outline-dark btn-sm rounded-pill px-3">기간별 조회</button>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </div>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.8/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>