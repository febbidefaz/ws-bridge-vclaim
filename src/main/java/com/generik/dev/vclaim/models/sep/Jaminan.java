package com.generik.dev.vclaim.models.sep;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Jaminan {
	private String lakaLantas;
	private String noLP;
	private Penjamin penjamin;
}