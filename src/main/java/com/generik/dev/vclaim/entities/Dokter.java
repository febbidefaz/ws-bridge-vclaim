package com.generik.dev.vclaim.entities;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value = "WSDOKTEROPV")
//@Table(value = "DOKTER")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Dokter {
	@Id
	@Column(value = "ID")
	private Long id;

	@Column(value = "DOKTER")
	private String dokter;
	
	@Column(value = "DOKTERALIAS")
	private String dokterOp;
	
	@Column(value = "KODE_DPJP")
	private Long kdBPJS;
}

