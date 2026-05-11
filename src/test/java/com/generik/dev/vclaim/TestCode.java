package com.generik.dev.vclaim;


import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.Locale;

public class TestCode {
	static public void main (String[] args) {
		LocalDate tgPx = LocalDate.now();
		int dayOfWeek = tgPx.getDayOfWeek().getValue();		
		String s = tgPx.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.getDefault());
		System.out.println(dayOfWeek );
		System.out.println(s);
		String jp = "13:00-15:00";
		System.out.println(Long.valueOf(jp.substring(0, jp.indexOf(':'))));
		
		
		System.out.println(Long.valueOf(dayOfWeek));
	}	
}
