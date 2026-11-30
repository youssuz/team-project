<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<title>PT 관리 플랫폼</title>
<style>
	:root{--p:#0D6EFD;--d:#14161a;--g:#f5f6f8;--t:#555}
	*{box-sizing:border-box;margin:0;font-family:'Pretendard',-apple-system,'Noto Sans KR',sans-serif}
	body{color:var(--d);background:#fff}a{text-decoration:none;color:inherit}
	header{position:sticky;top:0;z-index:9;display:flex;align-items:center;justify-content:space-between;padding:16px 6%;background:#fff;border-bottom:1px solid #eee}
	.logo{font-weight:800;font-size:20px}.logo b{color:var(--p)}
	nav{display:flex;gap:28px;font-size:15px}nav a:hover{color:var(--p)}
	.btn{padding:10px 20px;border-radius:8px;border:1px solid var(--d);background:#fff;cursor:pointer;font-size:14px}
	.btn.p{background:var(--p);border-color:var(--p);color:#fff}
	.demo{position:fixed;right:16px;bottom:16px;z-index:99;background:var(--d);color:#fff;padding:6px;border-radius:30px;display:flex;gap:4px}
	.demo button{border:0;background:none;color:#fff;padding:8px 16px;border-radius:24px;cursor:pointer}.demo button.on{background:var(--p)}
	.hero{min-height:480px;display:flex;flex-direction:column;justify-content:center;padding:0 6%;color:#fff;background:linear-gradient(120deg,#14161acc,#14161a88),url(https://images.unsplash.com/photo-1534438327276-14e5300c3a48?w=1600) center/cover}
	.hero h1{font-size:44px;line-height:1.3;margin-bottom:16px}.hero p{max-width:560px;opacity:.9;margin-bottom:28px;line-height:1.7}
	.hero .row{display:flex;gap:12px}.hero .btn{border-color:#fff;color:#fff;background:none}.hero .btn.p{border-color:var(--p);background:var(--p)}
	section{padding:70px 6%}section h2{font-size:28px;margin-bottom:8px}.sub{color:var(--t);margin-bottom:32px}
	.grid{display:grid;gap:20px}.g3{grid-template-columns:repeat(auto-fit,minmax(240px,1fr))}.g4{grid-template-columns:repeat(auto-fit,minmax(200px,1fr))}
	.card{background:var(--g);border-radius:16px;padding:26px}.card .ic{font-size:30px;margin-bottom:10px}.card h3{margin-bottom:8px;font-size:18px}.card p{color:var(--t);font-size:14px;line-height:1.6}
	.alt{background:var(--g)}.alt .card{background:#fff}
	.steps{counter-reset:s}.steps .card::before{counter-increment:s;content:counter(s);display:inline-flex;width:30px;height:30px;border-radius:50%;background:var(--p);color:#fff;align-items:center;justify-content:center;margin-bottom:10px;font-weight:700}
	.roles{grid-template-columns:repeat(auto-fit,minmax(280px,1fr))}.roles .card{border:2px solid #eee;background:#fff}.roles li{margin:8px 0 0 18px;font-size:14px;color:var(--t)}
	.cta{background:var(--d);color:#fff;text-align:center}.cta .btn{margin-top:20px}
	/* app */
	.app{display:none;min-height:100vh;background:var(--g)}body.in .app{display:flex}body.in .pub{display:none}
	.side{width:230px;background:var(--d);color:#fff;padding:24px 16px;position:sticky;top:0;height:100vh}
	.side .logo{margin:0 8px 28px}.side a{display:block;padding:12px;border-radius:8px;margin-bottom:4px;font-size:14px;color:#bbb}.side a.on,.side a:hover{background:#262a31;color:#fff}
	.main{flex:1;padding:28px 4%}.top{display:flex;justify-content:space-between;align-items:center;margin-bottom:24px}
	.top h2{font-size:24px}.badge{background:#ffe9de;color:var(--p);padding:4px 12px;border-radius:20px;font-size:13px;font-weight:600}
	.panel{background:#fff;border-radius:16px;padding:22px}.panel h3{font-size:16px;margin-bottom:14px}
	.kpi{font-size:30px;font-weight:800}.kpi small{font-size:13px;color:var(--t);font-weight:400;display:block}
	.bar{height:10px;background:#eee;border-radius:6px;overflow:hidden;margin:6px 0 14px}.bar i{display:block;height:100%;background:var(--p)}
	.lbl{display:flex;justify-content:space-between;font-size:13px}
	.two{display:grid;grid-template-columns:2fr 1fr;gap:20px;margin-top:20px}
	@media(max-width:800px){.two{grid-template-columns:1fr}.side{display:none}nav{display:none}.hero h1{font-size:30px}}
	table{width:100%;border-collapse:collapse;font-size:14px}td,th{padding:10px 6px;border-bottom:1px solid #f0f0f0;text-align:left}
	.tag{padding:3px 10px;border-radius:12px;font-size:12px;background:#e8f0ff;color:#2b5cd9}.tag.o{background:#ffe9de;color:var(--p)}
	.chart{display:flex;align-items:flex-end;gap:10px;height:120px}.chart div{flex:1;background:#ffd2bd;border-radius:6px 6px 0 0;position:relative}.chart div.h{background:var(--p)}.chart span{position:absolute;bottom:-20px;left:0;right:0;text-align:center;font-size:11px;color:var(--t)}
</style>
</head>
<body>
<div class="pub">
	<header>
		<div class="logo">PT<b>Manager</b></div>
		<nav>
			<a href="#feat">서비스 소개</a>
			<a href="#how">이용 방법</a>
			<a href="#roles">역할별 기능</a>
			<a href="#rec">루틴 추천</a>
		</nav>
		<div>
			<button class="btn" onclick="location.href='<c:url value='/user/login' />'">로그인</button>
			<button class="btn p" onclick="location.href='<c:url value='/user/register' />'">회원가입</button>
		</div>
	</header>
	
	<div class="hero">
		<h1>트레이너와 회원이 함께 만드는<br>데이터 기반 PT 기록</h1>
		<p>운동 식단 신체 기록을 한 곳에서<br>트레이너는 담당 회원의 루틴을 직접 설계하고 변화를 확인하며, 회원은 운동 기록을 한 눈에 봅니다.</p>
		<div class="row">
			<button class="btn p" onclick="location.href='<c:url value='/user/login' />'">시작하기</button>
			<button class="btn" onclick="location.hash='feat'">서비스 둘러보기</button>
		</div>
	</div>
	
	<section id="feat">
		<h2>핵심 기능</h2>
		<div class="grid g4">
			<div class="card">
				<div class="ic">🔗</div>
				<h3>트레이너-회원 연결</h3>
				<p>1:N 관계로 담당 회원을 관리하고 회원은 담당 트레이너와 연결됩니다.</p>
			</div>
			<div class="card">
				<div class="ic">📋</div>
				<h3>루틴 배정</h3>
				<p>트레이너가 작성한 루틴이 회원에게 바로 배정됩니다.</p>
			</div>
			<div class="card">
				<div class="ic">🥗</div>
				<h3>통합 기록</h3>
				<p>운동, 식단, 신체 측정 기록을 하나의 시스템에서 관리합니다.</p>
			</div>
			<div class="card">
				<div class="ic">📑</div>
				<h3>루틴 추천</h3>
				<p>PT를 이용하지 않는 회원에게도 루틴 추천 기능을 제공합니다.</p>
			</div>
		</div>
	</section>
	
	<section class="alt" id="how">
		<h2>이용 방법</h2>
		<p class="sub">3단계로 시작하세요.</p>
		<div class="grid g3 steps">
			<div class="card">
				<h3>회원가입 및 역할 선택</h3>
				<p>트레이너 / PT 회원 / 일반 회원 중 선택</p>
			</div>
			<div class="card">
				<h3>트레이너 연결</h3>
				<p>트레이너가 본인 회원을 찾아서 등록 (없어도 이용 가능)</p>
			</div>
			<div class="card">
				<h3>운동하고 기록하기</h3>
				<p>루틴 수행, 식단·신체 기록, 수행률 확인</p>
			</div>
		</div>
	</section>
	
	<section id="roles">
		<h2>역할별 맞춤 기능</h2>
		<p class="sub">역할에 따라 화면이 달라집니다.</p>
		<div class="grid roles">
			<div class="card">
				<h3>🏋️ 트레이너</h3>
				<ul>
					<li>담당 회원 목록 및 상세 관리</li>
					<li>회원별 루틴 작성/수정</li>
					<li>회원별 운동 수행 및 신체 변화 확인</li>
				</ul>
			</div>
			<div class="card">
				<h3>🙋 PT 회원</h3>
				<ul>
					<li>배정된 루틴 확인</li>
					<li>운동, 식단, 신체 기록</li>
					<li>트레이너 피드백 확인</li>
				</ul>
			</div>
			<div class="card">
				<h3>👤 일반 회원</h3>
				<ul>
					<li>트레이너 없이 독립적으로 사용</li>
					<li>나만의 루틴 관리</li>
					<li>추천 루틴 활용</li>
				</ul>
			</div>
		</div>
	</section>
	
	<section class="alt" id="rec">
		<h2>운동 기록 기반 루틴 추천</h2>
		<p class="sub">최근 수행 빈도가 낮은 부위를 분석해 해당 부위 종목을 먼저 추천합니다.</p>
		<div class="panel" style="max-width:560px">
			<div class="lbl">
				<span>가슴</span><span>주 3회</span>
			</div>
			<div class="bar">
				<i style="width:85%"></i>
			</div>
			<div class="lbl">
				<span>등</span><span>주 2회</span>
			</div>
			<div class="bar">
				<i style="width:60%"></i>
			</div>
			<div class="lbl">
				<span>
					하체<b style="color:var(--p)">← 추천 우선</b>
				</span>
				<span>주 0회</span>
			</div>
			<div class="bar">
				<i style="width:3%"></i>
			</div>
		</div>
	</section>
	
	<section class="cta">
		<h2>지금 운동 기록을 시작하세요</h2>
		<button class="btn p" onclick="location.href='<c:url value='/user/login' />'">시작하기</button>
	</section>
</div>
</body>
</html>