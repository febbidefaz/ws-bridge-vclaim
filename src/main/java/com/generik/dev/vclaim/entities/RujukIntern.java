package com.generik.dev.vclaim.entities;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Table(value="RUJUKINTERN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RujukIntern {
/*
	[id] [int] IDENTITY(1,1) NOT NULL,
	[no_sep] [nvarchar](25) NULL,
	[no_surat] [nvarchar](25) NULL,
	[tgl_rujukan_internal] [date] NULL,
	[kd_poli_tuj] [nvarchar](5) NULL,
	[usr] [nvarchar](20) NULL, */
	
	@Id
	private Long id;
	private String noSep;
	private String noSurat;
	private LocalDate tglRujukanInternal;
	private String kdPoliTuj;
	@Column(value = "usr")
	private String user;
}
