package br.ufrn.imd;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MatriculaTest {

    private static Matricula novaMatricula(double n1, double n2, double n3, int freq) {
        Discente disc = new Discente(); disc.setNome("Aluno"); disc.setMatricula(1);
        Docente prof = new Docente(); prof.setNome("Prof"); prof.setSiape(123);
        Disciplina d = new Disciplina(); d.setCodigo("IMD000"); d.setNome("X");
        Turma t = new Turma(prof, d);

        Matricula m = new Matricula(disc, t);
        m.cadastrarNota1(BigDecimal.valueOf(n1));
        m.cadastrarNota2(BigDecimal.valueOf(n2));
        m.cadastrarNota3(BigDecimal.valueOf(n3));
        m.cadastrarFrequencia(freq);
        return m;
    }

    @ParameterizedTest
    @CsvSource({
            "7.0, 8.0, 9.0, 80, APR",
            "5.5, 5.5, 5.5, 80, REC",
            "2.0, 2.0, 2.0, 90, REP",
            "8.0, 8.0, 8.0, 70, REPF",
            "2.0, 2.0, 2.0, 70, REPMF"
    })
    void consolidarRetornaStatusEsperado(double n1, double n2, double n3, int freq, StatusAprovacao esperado) {
        Matricula m = novaMatricula(n1, n2, n3, freq);
        m.consolidarParcialmente();
        assertEquals(esperado, m.getStatus());
    }

    @Test
    void reposicaoPodeAprovar() {
        Matricula m = novaMatricula(8.0, 3.0, 8.0, 90);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.REC, m.getStatus());

        m.cadastrarNotaReposicao(new BigDecimal("7.0"));
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.APR, m.getStatus());
    }

    @Test
    void bordaFrequencia75NaoReprova() {
        Matricula m = novaMatricula(6.0, 6.0, 6.0, 75);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.APR, m.getStatus());
    }

    @Test
    void bordaFrequencia74Reprova() {
        Matricula m = novaMatricula(10.0, 10.0, 10.0, 74);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.REPF, m.getStatus());
    }

    @Test
    void notaExatamenteQuatroPermiteApr() {
        Matricula m = novaMatricula(4.0, 8.0, 6.0, 80);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.APR, m.getStatus());
    }

    @Test
    void notaAbaixoDeQuatroForcaRec() {
        Matricula m = novaMatricula(9.0, 3.9, 9.0, 85);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.REC, m.getStatus());
    }

    @Test
    void reposicaoBaixaNaoAprova() {
        Matricula m = novaMatricula(9.0, 3.5, 9.0, 85);
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.REC, m.getStatus());

        m.cadastrarNotaReposicao(new BigDecimal("3.9"));
        m.consolidarParcialmente();
        assertEquals(StatusAprovacao.REC, m.getStatus());
    }

    @Test
    void notaInvalidaLancaExcecao() {
        Matricula m = novaMatricula(5, 5, 5, 80);
        assertThrows(IllegalArgumentException.class, () -> m.cadastrarNota1(new BigDecimal("-1")));
        assertThrows(IllegalArgumentException.class, () -> m.cadastrarNota2(new BigDecimal("11")));
    }

    @Test
    void frequenciaInvalidaLancaExcecao() {
        Matricula m = novaMatricula(5, 5, 5, 80);
        assertThrows(IllegalArgumentException.class, () -> m.cadastrarFrequencia(-1));
        assertThrows(IllegalArgumentException.class, () -> m.cadastrarFrequencia(101));
    }

    @Test
    void consolidarSemDadosLanca() {
        Discente disc = new Discente(); disc.setNome("Aluno"); disc.setMatricula(1);
        Docente prof = new Docente(); prof.setNome("Prof"); prof.setSiape(123);
        Disciplina d = new Disciplina(); d.setCodigo("IMD000"); d.setNome("X");
        Turma t = new Turma(prof, d);
        Matricula m = new Matricula(disc, t);

        assertThrows(IllegalStateException.class, m::consolidarParcialmente);
    }
}
