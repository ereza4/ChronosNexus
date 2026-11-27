"""Kontrolle të pavarura të interpretimit të kampionëve JFR."""
import unittest
from profilizo_performance import analizo_kampionet, status_procesi


def frame(cls, method):
    return {"method": {"type": {"name": cls}, "name": method}}


def sample(frames, thread="main", event="jdk.ExecutionSample"):
    return {"type": event, "values": {"sampledThread": {"javaName": thread},
                                      "stackTrace": {"frames": frames}}}


class TestProfilizim(unittest.TestCase):
    def test_afer_dhe_perfshire(self):
        f = frame("algoritme/ShperndarjeGreedy", "kufijteDrejtMarresit")
        g = frame("algoritme/ShperndarjeGreedy", "planifiko")
        n, missing, near, inclusive = analizo_kampionet([
            sample([frame("java/util/HashMap", "get"), f, f, g]), sample([g])])
        self.assertEqual((n, missing), (2, 0))
        self.assertEqual(near[f"algoritme.ShperndarjeGreedy.kufijteDrejtMarresit"], 1)
        self.assertEqual(inclusive["algoritme.ShperndarjeGreedy.kufijteDrejtMarresit"], 1)
        self.assertEqual(inclusive["algoritme.ShperndarjeGreedy.planifiko"], 2)

    def test_filtrim_thread_dhe_lloj(self):
        f = frame("graf/Dijkstra", "gjejRrugen")
        n, missing, near, inclusive = analizo_kampionet([
            sample([f], "monitor-heap"), sample([f], event="jdk.NativeMethodSample"), sample([f])])
        self.assertEqual((n, missing, sum(near.values()), sum(inclusive.values())), (1, 0, 1, 1))

    def test_korniza_mungon_dhe_lambda(self):
        n, missing, near, _ = analizo_kampionet([
            sample([]), sample([frame("java/lang/String", "hashCode")]),
            sample([frame("algoritme/X$$Lambda.0xabc", "apply"), frame("algoritme/X", "plan")])])
        self.assertEqual((n, missing, sum(near.values())), (3, 2, 1))
        self.assertEqual(near["algoritme.X.plan"], 1)

    def test_pa_kampione(self):
        self.assertEqual(analizo_kampionet([])[:2], (0, 0))

    def test_statuset(self):
        self.assertEqual(status_procesi(0, False, "METRIKA|1|2"), "OK")
        self.assertEqual(status_procesi(0, False, "NGARKUAR|1"), "ERROR")
        self.assertEqual(status_procesi(3, False, "OutOfMemoryError"), "MEMORY_LIMIT")
        self.assertEqual(status_procesi(None, True, "NGARKUAR|1"), "TIMEOUT")
        self.assertEqual(status_procesi(3, False, "GABIM|test"), "ERROR")


if __name__ == "__main__":
    unittest.main(verbosity=2)
