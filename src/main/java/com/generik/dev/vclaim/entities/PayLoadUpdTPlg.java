package com.generik.dev.vclaim.entities;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value="PAYLOADUPDTPLG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PayLoadUpdTPlg {
	@Id
	private Long id;
	private Long appoId;
	private LocalDate tglPulang;
	private String noSep;
	@Column(value = "USR")
	private String user;
	private String statusPulang;
	private String noSuratMeninggal;
	private LocalDate tglMeninggal;
	private String noLPManual;
}

