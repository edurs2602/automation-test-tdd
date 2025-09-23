package br.ufrn.imd;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public class Matricula {

	private static final int MIN_FREQ = 75;
	private static final BigDecimal QUATRO = new BigDecimal("4.0");
	private static final BigDecimal TRES = new BigDecimal("3.0");
	private static final BigDecimal SEIS = new BigDecimal("6.0");

	private final Discente discente;
	private final Turma turma;

	private BigDecimal nota1;
	private BigDecimal nota2;
	private BigDecimal nota3;
	private Integer frequencia;

	private BigDecimal notaReposicao;
	private StatusAprovacao status;

	Matricula(Discente discente, Turma turma) {
		this.discente = Objects.requireNonNull(discente);
		this.turma = Objects.requireNonNull(turma);
	}

	public Discente getDiscente() { return discente; }
	public Turma getTurma() { return turma; }
	public BigDecimal getNota1() { return nota1; }
	public BigDecimal getNota2() { return nota2; }
	public BigDecimal getNota3() { return nota3; }
	public Integer getFrequencia() { return frequencia; }
	public StatusAprovacao getStatus() { return status; }
	public BigDecimal getNotaReposicao() { return notaReposicao; }

	public void cadastrarNota1(BigDecimal n) { validarNota(n); this.nota1 = n; }
	public void cadastrarNota2(BigDecimal n) { validarNota(n); this.nota2 = n; }
	public void cadastrarNota3(BigDecimal n) { validarNota(n); this.nota3 = n; }

	public void cadastrarFrequencia(Integer f) {
		if (f == null || f < 0 || f > 100) throw new IllegalArgumentException();
		this.frequencia = f;
	}

	public void cadastrarNotaReposicao(BigDecimal n) {
		validarNota(n);
		this.notaReposicao = n;
	}

	private void validarNota(BigDecimal n) {
		if (n == null || n.compareTo(BigDecimal.ZERO) < 0 || n.compareTo(BigDecimal.TEN) > 0)
			throw new IllegalArgumentException();
	}

	private void exigirDadosParaConsolidar() {
		if (nota1 == null || nota2 == null || nota3 == null || frequencia == null)
			throw new IllegalStateException();
	}

	public BigDecimal calcularMediaParcial() {
		if (nota1 == null || nota2 == null || nota3 == null)
			throw new IllegalStateException();
		BigDecimal[] efetivas = notasEfetivasComReposicao();
		return efetivas[0].add(efetivas[1]).add(efetivas[2])
				.divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP);
	}

	private BigDecimal[] notasEfetivasComReposicao() {
		BigDecimal n1 = nota1, n2 = nota2, n3 = nota3;
		if (notaReposicao != null) {
			if (n1.compareTo(n2) <= 0 && n1.compareTo(n3) <= 0) n1 = notaReposicao;
			else if (n2.compareTo(n1) <= 0 && n2.compareTo(n3) <= 0) n2 = notaReposicao;
			else n3 = notaReposicao;
		}
		return new BigDecimal[]{n1, n2, n3};
	}

	public void consolidarParcialmente() {
		exigirDadosParaConsolidar();
		BigDecimal[] efetivas = notasEfetivasComReposicao();
		BigDecimal n1 = efetivas[0], n2 = efetivas[1], n3 = efetivas[2];
		BigDecimal media = n1.add(n2).add(n3).divide(new BigDecimal("3"), 2, RoundingMode.HALF_UP);

		boolean freqInsuficiente = frequencia < MIN_FREQ;
		boolean mediaBaixa = media.compareTo(TRES) < 0;
		boolean mediaAlta = media.compareTo(SEIS) >= 0;
		boolean todasNotasMinimas = n1.compareTo(QUATRO) >= 0 && n2.compareTo(QUATRO) >= 0 && n3.compareTo(QUATRO) >= 0;

		if (freqInsuficiente && mediaBaixa) status = StatusAprovacao.REPMF;
		else if (freqInsuficiente) status = StatusAprovacao.REPF;
		else if (mediaBaixa) status = StatusAprovacao.REP;
		else if (mediaAlta && todasNotasMinimas) status = StatusAprovacao.APR;
		else status = StatusAprovacao.REC;
	}
}
