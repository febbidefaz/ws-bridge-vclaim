package com.generik.dev.vclaim.entities;

import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;

@Table(value = "REQUESTCTRL")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ReqPxCtrl {
	@Id
	private Long id;
	private String noSEP;
	private String kodeDokter;
	private String poliKontrol;
	private LocalDate tglRencanaKontrol;
	@Column(value = "USR")
	private String user;
}
