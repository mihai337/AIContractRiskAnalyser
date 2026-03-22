package licenta.mihai.aicontractriskanalyser.feature.navigation

sealed interface AppRoute {
    val route: String

    data object Auth : AppRoute {
        override val route: String = "auth"
    }

    data object Upload : AppRoute {
        override val route: String = "upload"
    }

    data object Contracts : AppRoute {
        override val route: String = "contracts"
    }

    data object Rules : AppRoute {
        override val route: String = "rules"
    }

    data object ContractDetails : AppRoute {
        override val route: String = "contract/{contractId}"
        const val contractIdArg = "contractId"

        fun create(contractId: String): String = "contract/$contractId"
    }
}

