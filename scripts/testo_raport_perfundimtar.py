"""Testet e konsolidimit te eksperimenteve (vetem Python standard)."""
import contextlib
import csv
import io
import math
import tempfile
import unittest
from pathlib import Path
from statistics import mean, stdev

import raport_perfundimtar as rp


ALG = ['eksperiment', 'dataset', 'varianti', 'perseritja', 'seed', 'planete',
       'rruge', 'kerkesa', 'koheNs', 'nyjeEksploruara', 'kerkimeDijkstra', 'rezultat']
CACHE = ['eksperiment', 'dataset', 'varianti', 'perseritja', 'seed',
         'kerkesa', 'koheNs', 'kerkimeDijkstra', 'rezultat']
SCALE = ['dataset', 'varianti', 'seed', 'kufiriSekonda', 'kufiriHeapMiB',
         'oreSimulimi', 'buxheti', 'kerkesaRrugesh', 'status', 'kohaTotaleSekonda', 'heapPikMiB']
RAW = ['dataset', 'ore', 'seed', 'vonesaMaksOre', 'dorezuara']
STATS = ['dataset', 'ore', 'perseritje', 'seedFillestar', 'vonesaMaksOre',
         'dorezuaraMes', 'dorezuaraSD', 'dorezuaraCI95Poshte', 'dorezuaraCI95Siper',
         'deltaDorezuaraVsZeroMes', 'deltaCI95Poshte', 'deltaCI95Siper']


def shkruaj(p, fields, records):
    with p.open('w', newline='', encoding='utf-8') as f:
        w = csv.DictWriter(f, fieldnames=fields)
        w.writeheader()
        w.writerows(records)


def alg(v='rruge', a=10, b=10):
    x = []
    for i in (1, 2):
        for var, val in [('pa_ndalim' if v == 'rruge' else 'greedy', a),
                         ('hershem' if v == 'rruge' else 'dp', b)]:
            x.append(dict(eksperiment=v, dataset='small', varianti=var,
                          perseritja=i, seed=2026, planete=100, rruge=500,
                          kerkesa=20, koheNs=1000000 * i, nyjeEksploruara=100,
                          kerkimeDijkstra=20, rezultat=val))
    return x


def cache():
    rows = []
    for rep in (1, 2):
        for var, lookups in [('mbushje_filles', 20), ('selektiv', 2), ('nga_zero', 20)]:
            rows.append(dict(eksperiment='cache_skenare_bllokim_perdorur',
                dataset='small', varianti=var, perseritja=rep, seed=2026,
                kerkesa=20, koheNs=1000000 * rep, kerkimeDijkstra=lookups,
                rezultat=lookups))
    return rows


def scale(status='TIMEOUT'):
    return [dict(dataset='large', varianti='integruar_grupuar', seed=2026,
                 kufiriSekonda=30, kufiriHeapMiB=2048, oreSimulimi=24,
                 buxheti=100, kerkesaRrugesh=40, status=status,
                 kohaTotaleSekonda=30.03 if status == 'TIMEOUT' else 12.0,
                 heapPikMiB='' if status == 'TIMEOUT' else 200)]


def monte():
    pro, summary = [], []
    xs = [100 + i % 7 for i in range(30)]
    for delay in (0, 4):
        ys = xs if delay == 0 else [x - (i % 3) for i, x in enumerate(xs)]
        for i, y in enumerate(ys):
            pro.append(dict(dataset='small', ore=24, seed=2026 + i,
                            vonesaMaksOre=delay, dorezuara=y))
        mes, sd = mean(ys), stdev(ys)
        half = 1.96 * sd / math.sqrt(len(ys))
        ds = [0] * len(xs) if delay == 0 else [y - x for x, y in zip(xs, ys)]
        dm, dsd = mean(ds), stdev(ds)
        dh = 1.96 * dsd / math.sqrt(len(ds))
        summary.append(dict(dataset='small', ore=24, perseritje=30, seedFillestar=2026,
                  vonesaMaksOre=delay, dorezuaraMes=f'{mes:.6f}',
                  dorezuaraSD=f'{sd:.6f}', dorezuaraCI95Poshte=f'{mes-half:.6f}',
                  dorezuaraCI95Siper=f'{mes+half:.6f}',
                  deltaDorezuaraVsZeroMes=f'{dm:.6f}',
                  deltaCI95Poshte=f'{dm-dh:.6f}', deltaCI95Siper=f'{dm+dh:.6f}'))
    return pro, summary


class TestRaporti(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name)
        self.a, self.c, self.s = [self.root / x for x in ('alg.csv', 'cache.csv', 'scale.csv')]
        self.p, self.st = [self.root / x for x in ('prova.csv', 'stat.csv')]
        shkruaj(self.a, ALG, alg())
        shkruaj(self.c, CACHE, cache())
        shkruaj(self.s, SCALE, scale())
        pro, stat = monte()
        shkruaj(self.p, RAW, pro)
        shkruaj(self.st, STATS, stat)

    def test_01_kohe_mediane_dhe_krahasim(self):
        results, pairs = rp.algoritmo(self.a)
        self.assertEqual(len(results), 2)
        self.assertEqual(len(pairs), 1)
        self.assertAlmostEqual(float(pairs[0]['raportBazaMbiVariantin']), 1)
        self.assertEqual(pairs[0]['rezultatKorrekt'], 'PO')

    def test_02_dijkstra_kosto_jokonsistente(self):
        rows = alg(b=11)
        shkruaj(self.a, ALG, rows)
        with self.assertRaisesRegex(ValueError, 'nuk japin te njejten kosto'):
            rp.algoritmo(self.a)

    def test_03_knapsack_dp_me_i_dobet(self):
        shkruaj(self.a, ALG, alg(v='knapsack', a=20, b=19))
        with self.assertRaisesRegex(ValueError, 'DP'):
            rp.algoritmo(self.a)

    def test_04_algoritme_perseritje_e_dyfishuar(self):
        rows = alg()
        shkruaj(self.a, ALG, rows + [rows[0]])
        with self.assertRaisesRegex(ValueError, 'dyfishuar'):
            rp.algoritmo(self.a)

    def test_05_cache_permbledhja(self):
        results, pairs = rp.cache_skenare(self.c)
        self.assertEqual(len(results), 3)
        self.assertEqual(len(pairs), 1)
        self.assertIn('cache=e_ngrohte', pairs[0]['parametrat'])

    def test_06_cache_paprekur_sduhet_invalidim(self):
        rows = cache()
        for r in rows:
            r['eksperiment'] = 'cache_skenare_bllokim_paprekur'
        shkruaj(self.c, CACHE, rows)
        with self.assertRaisesRegex(ValueError, 'paperdorur'):
            rp.cache_skenare(self.c)

    def test_07_cache_global_invalidon_gjithcka(self):
        rows = cache()
        for r in rows:
            r['eksperiment'] = 'cache_skenare_permiresim_global'
        shkruaj(self.c, CACHE, rows)
        with self.assertRaisesRegex(ValueError, 'global'):
            rp.cache_skenare(self.c)

    def test_08_timeout_pa_kohe_ose_memorie_te_shpikur(self):
        results = rp.shkallezueshmeri(self.s)
        self.assertEqual(results[0]['status'], 'TIMEOUT')
        self.assertEqual(results[0]['koheMedianMs'], '')
        self.assertEqual(results[0]['heapPikMiB'], '')

    def test_09_grup_mixed_nuk_quhet_i_suksesshem(self):
        shkruaj(self.s, SCALE, scale() + scale('OK'))
        self.assertEqual(rp.shkallezueshmeri(self.s)[0]['status'], 'MIXED')

    def test_10_ic_dhe_diferenca_e_ciftuar(self):
        results = rp.pasiguri(self.p, self.st)
        self.assertEqual(len(results), 2)
        self.assertIn('deltaVsZero=-', results[1]['shenim'])
        self.assertNotEqual(results[1]['ci95Poshte'], '')

    def test_11_refuzon_mesatare_te_sajuar(self):
        _, r = monte()
        r[1]['dorezuaraMes'] = '200'
        shkruaj(self.st, STATS, r)
        with self.assertRaisesRegex(ValueError, 'nuk perputhet'):
            rp.pasiguri(self.p, self.st)

    def test_12_refuzon_seed_te_dyfishuar(self):
        p, _ = monte()
        shkruaj(self.p, RAW, p + [p[0]])
        with self.assertRaisesRegex(ValueError, 'dyfishuar'):
            rp.pasiguri(self.p, self.st)

    def test_13_raporti_i_plote_me_dy_csv(self):
        with contextlib.redirect_stdout(io.StringIO()):
            out, comp = rp.krijo(self.a, self.c, self.s, self.p, self.st, self.root / 'raport')
        self.assertEqual((len(out), len(comp)), (8, 2))
        self.assertEqual(len(rp.lexo(self.root / 'raport/hapi8_matje.csv',
                                      rp.KOLONAT_MATJE)), 8)
        self.assertEqual(len(rp.lexo(self.root / 'raport/hapi8_krahasime.csv',
                                      rp.KOLONAT_KRAHASIM)), 2)

    def test_14_gabimi_nuk_shkruan_raport_te_pjesshem(self):
        self.st.unlink()
        with self.assertRaisesRegex(ValueError, 'Mungon CSV'):
            rp.krijo(self.a, self.c, self.s, self.p, self.st, self.root / 'raport')
        self.assertFalse((self.root / 'raport').exists())

    def test_16_permbledh_large_opsionale(self):
        f = self.root / 'large.csv'
        rows = alg()
        for r in rows:
            r['dataset'] = 'large'
            r['planete'] = 10000
            r['rruge'] = 100000
        shkruaj(f, ALG, rows)
        with contextlib.redirect_stdout(io.StringIO()):
            out, comp = rp.krijo(self.a, self.c, self.s, self.p, self.st,
                                 self.root / 'raport', large=f)
        self.assertEqual((len(out), len(comp)), (10, 3))

    def test_15_nuk_pranon_nan_ose_kolona_te_mangeta(self):
        rows = scale('OK')
        rows[0]['heapPikMiB'] = 'NaN'
        shkruaj(self.s, SCALE, rows)
        with self.assertRaisesRegex(ValueError, 'heapPikMiB'):
            rp.shkallezueshmeri(self.s)


if __name__ == '__main__':
    unittest.main(verbosity=2)
