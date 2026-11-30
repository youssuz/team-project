package controller.utils;

import java.sql.Date;

// 운동, 식단 기록 컨트롤러에서 같이 쓰는 변환 메소드
public class RecordParamUtils {

	public static boolean isEmpty(String value) {
		return value == null || value.trim().equals("");
	}

	// 빈 문자열이면 null
	public static String toText(String value) {
		if (isEmpty(value)) {
			return null;
		}
		return value.trim();
	}

	// 날짜 변환
	public static Date toDate(String value) {
		if (isEmpty(value)) {
			return null;
		}
		try {
			return Date.valueOf(value.trim());
		} catch (IllegalArgumentException e) {
			throw new IllegalArgumentException("날짜 형식이 올바르지 않습니다.");
		}
	}

	public static Integer toInteger(String value) {
		if (isEmpty(value)) {
			return null;
		}
		return Integer.parseInt(value.trim());
	}

	public static Double toDouble(String value) {
		if (isEmpty(value)) {
			return null;
		}
		return Double.parseDouble(value.trim());
	}
}
