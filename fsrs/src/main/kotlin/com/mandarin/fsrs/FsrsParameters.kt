package com.mandarin.fsrs

/**
 * FSRS-5 parameter vector (19 weights) plus retention target.
 *
 * Default weights from the FSRS-5 paper. Per-user weights are fitted
 * by the optimizer once enough ReviewLog history (~1 000 reviews) exists;
 * until then, start every user on these defaults.
 */
data class FsrsParameters(
    val w: DoubleArray = DEFAULT_WEIGHTS.clone(),
    /** Desired probability of recall at the scheduled review time. */
    val retentionTarget: Double = 0.9,
) {
    // DoubleArray equality requires manual override
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is FsrsParameters) return false
        return retentionTarget == other.retentionTarget && w.contentEquals(other.w)
    }

    override fun hashCode(): Int = 31 * w.contentHashCode() + retentionTarget.hashCode()

    companion object {
        val DEFAULT_WEIGHTS = doubleArrayOf(
            // w[0..3]: initial stability S₀ for ratings Again/Hard/Good/Easy
            0.40255, 1.18385, 3.1262, 15.4722,
            // w[4..5]: initial difficulty D₀ base and scale
            7.2102, 0.5316,
            // w[6..7]: difficulty update delta and mean-reversion weight
            1.0651, 0.06790,
            // w[8..10]: recall stability multiplier components
            1.53586, 0.1544, 1.00914,
            // w[11..14]: forget stability components
            1.93738, 0.11890, 0.29605, 2.2700,
            // w[15..16]: hard penalty and easy bonus for recall stability
            0.15900, 2.9898,
            // w[17..18]: short-term stability exponent and offset
            0.51, 0.1367,
        )
    }
}
