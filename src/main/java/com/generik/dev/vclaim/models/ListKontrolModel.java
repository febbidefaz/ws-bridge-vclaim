package com.generik.dev.vclaim.models;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ListKontrolModel {	
	private String noSuratKontrol;
    private String tglRencanaKontrol;
    private String namaDokter;
		
}
