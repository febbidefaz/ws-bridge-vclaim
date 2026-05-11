package com.generik.dev.vclaim.entities;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value="REQUESTSPRI")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class ReqSpri {
	@Id
	private Long id;
	private String noKartu;
	private String kodeDokter;
	private String poliKontrol;
	private LocalDate tglRencanaKontrol;
	@Column(value="USR")
	private String user;
}	
