package com.generik.dev.vclaim.entities;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value="PAYLOADBACKFINGER")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PayLoadBackFinger {
/*
                "noKartu": "0001300759569",
                 "tglSep": "2021-03-26",
                 "jnsPelayanan": "1",
                 "jnsPengajuan": "2",
                 "keterangan": "Hari libur",
                 "user": "Coba Ws" */
	@Id
	private Long id;
	private String noKartu;
	private LocalDate tglSep;
	private String jnsPelayanan;
	private String jnsPengajuan;
	private String keterangan;
	@Column(value = "USR")
	private String user;
	
}
