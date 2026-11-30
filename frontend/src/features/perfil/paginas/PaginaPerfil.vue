<script setup lang="ts">
import { computed, nextTick, onMounted, reactive, ref, useTemplateRef, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import BotaoPrincipal from '@/components/ui/BotaoPrincipal.vue'
import CabecalhoDaTela from '@/components/ui/CabecalhoDaTela.vue'
import CampoCidade from '@/components/ui/CampoCidade.vue'
import CampoTexto from '@/components/ui/CampoTexto.vue'
import AvisoDoFormulario from '@/features/autenticacao/componentes/AvisoDoFormulario.vue'
import { useSessao } from '@/features/autenticacao/composables/useSessao'
import { lerConsumo } from '@/features/viagens/divisao-de-custos'
import { ErroDaApi } from '@/lib/api'
import type { CidadeResumo } from '@/lib/cidades'
import {
  adivinharTipoChavePix,
  mascararChavePix,
  mascararTelefone,
  TIPOS_DE_CHAVE_PIX,
  validarChavePix,
  type TipoChavePix,
} from '@/lib/utils/chave-pix'
import { somenteDigitos } from '@/lib/utils/telefone'
import PainelVerificacaoUniversitaria from '@/features/verificacao/componentes/PainelVerificacaoUniversitaria.vue'

import { atualizarPerfil, buscarPerfil, type Perfil } from '../api'
import SuaConta from '../componentes/SuaConta.vue'
import {
  CHAVE_PIX_MAXIMO,
  CURSO_MAXIMO,
  FOTO_URL_MAXIMO,
  NOME_MAXIMO,
  normalizarPlaca,
  validarConsumo,
  validarFotoUrl,
  validarNome,
  validarPlaca,
  validarWhatsapp,
  VEICULO_COR_MAXIMO,
  VEICULO_MODELO_MAXIMO,
  VEICULO_PLACA_MAXIMO,
} from '../validacao'

/** Meu perfil (RF02): nome, foto, WhatsApp, curso, cidade natal e, para quem dá carona, a chave Pix. */
type Campo =
  | 'nome'
  | 'fotoUrl'
  | 'whatsapp'
  | 'curso'
  | 'cidadeNatal'
  | 'cidadeEstudo'
  | 'chavePix'
  | 'consumoKmPorLitro'
  | 'veiculoModelo'
  | 'veiculoCor'
  | 'veiculoPlaca'

const sessao = useSessao()
const router = useRouter()
const route = useRoute()

const formulario = reactive({
  nome: '',
  fotoUrl: '',
  whatsapp: '',
  curso: '',
  cidadeNatal: null as CidadeResumo | null,
  cidadeEstudo: null as CidadeResumo | null,
  tipoChavePix: '' as TipoChavePix | '',
  chavePix: '',
  /** Como a pessoa digitou, com vírgula: "12,5" */
  consumo: '',
  veiculoModelo: '',
  veiculoCor: '',
  veiculoPlaca: '',
})
const errosDosCampos = reactive<Partial<Record<Campo, string>>>({})
const situacao = ref<'carregando' | 'falha' | 'pronto'>('carregando')
const perfilAtual = ref<Perfil | null>(null)
const salvando = ref(false)
const aviso = ref('')
const salvo = ref(false)
const fotoQuebrada = ref(false)
const caixaDeAviso = useTemplateRef<InstanceType<typeof AvisoDoFormulario>>('caixaDeAviso')
const formularioEl = useTemplateRef<HTMLFormElement>('formularioEl')

const fotoParaMostrar = computed(() => {
  const url = formulario.fotoUrl.trim()
  return url && !validarFotoUrl(url) && !fotoQuebrada.value ? url : ''
})
const iniciais = computed(
  () =>
    formulario.nome
      .trim()
      .split(/\s+/)
      .filter(Boolean)
      .slice(0, 2)
      .map((parte) => parte[0]?.toUpperCase())
      .join('') || '?',
)

// Máscaras: o campo mostra o formato do tipo enquanto a pessoa digita
watch(
  () => formulario.whatsapp,
  (texto) => {
    const mascarado = mascararTelefone(texto)
    if (mascarado !== texto) formulario.whatsapp = mascarado
  },
)
watch(
  () => formulario.chavePix,
  (texto) => {
    const mascarado = mascararChavePix(formulario.tipoChavePix, texto)
    if (mascarado !== texto) formulario.chavePix = mascarado
  },
)
// Trocar o tipo apaga a chave digitada para o tipo anterior; escolher o primeiro tipo só remascara
watch(
  () => formulario.tipoChavePix,
  (tipo, anterior) => {
    formulario.chavePix = anterior ? '' : mascararChavePix(tipo, formulario.chavePix)
  },
)

const tipoDaChave = computed(() =>
  TIPOS_DE_CHAVE_PIX.find((tipo) => tipo.valor === formulario.tipoChavePix),
)

watch(
  () => formulario.fotoUrl,
  () => (fotoQuebrada.value = false),
)

function preencher(perfil: Perfil) {
  perfilAtual.value = perfil
  formulario.nome = perfil.nome
  formulario.fotoUrl = perfil.fotoUrl ?? ''
  formulario.whatsapp = perfil.whatsapp ? mascararTelefone(perfil.whatsapp) : ''
  formulario.curso = perfil.curso ?? ''
  formulario.cidadeNatal = perfil.cidadeNatal
  formulario.cidadeEstudo = perfil.cidadeEstudo
  const chave = perfil.chavePix ?? ''
  formulario.tipoChavePix = perfil.tipoChavePix ?? adivinharTipoChavePix(chave)
  formulario.chavePix = mascararChavePix(formulario.tipoChavePix, chave)
  formulario.consumo =
    perfil.consumoKmPorLitro === null ? '' : String(perfil.consumoKmPorLitro).replace('.', ',')
  formulario.veiculoModelo = perfil.veiculoModelo ?? ''
  formulario.veiculoCor = perfil.veiculoCor ?? ''
  formulario.veiculoPlaca = perfil.veiculoPlaca ?? ''
}

async function irParaEntrar() {
  await router.push({ name: 'entrar', query: { voltarPara: route.fullPath } })
}

async function carregar() {
  situacao.value = 'carregando'
  try {
    preencher(await buscarPerfil())
    situacao.value = 'pronto'
  } catch (erro) {
    if (erro instanceof ErroDaApi && erro.status === 401) await irParaEntrar()
    else situacao.value = 'falha'
  }
}

onMounted(carregar)

function validar(): boolean {
  errosDosCampos.nome = validarNome(formulario.nome)
  errosDosCampos.fotoUrl = validarFotoUrl(formulario.fotoUrl)
  errosDosCampos.whatsapp = validarWhatsapp(formulario.whatsapp)
  errosDosCampos.curso = undefined
  errosDosCampos.cidadeNatal = undefined
  errosDosCampos.cidadeEstudo = undefined
  errosDosCampos.chavePix = validarChavePix(formulario.tipoChavePix, formulario.chavePix)
  errosDosCampos.consumoKmPorLitro = validarConsumo(formulario.consumo)
  errosDosCampos.veiculoModelo = undefined
  errosDosCampos.veiculoCor = undefined
  errosDosCampos.veiculoPlaca = validarPlaca(formulario.veiculoPlaca)
  return Object.values(errosDosCampos).every((erro) => !erro)
}

async function focarPrimeiroErro() {
  await nextTick()
  formularioEl.value?.querySelector<HTMLInputElement>('[aria-invalid="true"]')?.focus()
}

async function mostrarAviso(mensagem: string) {
  aviso.value = mensagem
  await nextTick()
  caixaDeAviso.value?.focar()
}

async function salvar() {
  aviso.value = ''
  salvo.value = false
  if (!validar()) {
    await focarPrimeiroErro()
    return
  }

  salvando.value = true
  try {
    // Manda o formulário inteiro: campo vazio apaga o valor guardado
    const perfil = await atualizarPerfil({
      nome: formulario.nome.trim(),
      fotoUrl: formulario.fotoUrl.trim(),
      whatsapp: somenteDigitos(formulario.whatsapp),
      curso: formulario.curso.trim(),
      cidadeNatalId: formulario.cidadeNatal?.id ?? null,
      cidadeEstudoId: formulario.cidadeEstudo?.id ?? null,
      chavePix: formulario.chavePix.trim(),
      tipoChavePix: formulario.chavePix.trim() ? formulario.tipoChavePix || null : null,
      consumoKmPorLitro: lerConsumo(formulario.consumo) ?? null,
      veiculoModelo: formulario.veiculoModelo.trim(),
      veiculoCor: formulario.veiculoCor.trim(),
      veiculoPlaca: normalizarPlaca(formulario.veiculoPlaca),
    })
    preencher(perfil)
    if (sessao.usuario) sessao.usuario = { ...sessao.usuario, nome: perfil.nome }
    salvo.value = true
  } catch (erro) {
    if (!(erro instanceof ErroDaApi)) {
      await mostrarAviso('Não foi possível salvar agora. Confira sua conexão e tente de novo.')
    } else if (erro.status === 401) {
      await irParaEntrar()
    } else if (erro.codigo === 'DADOS_INVALIDOS') {
      errosDosCampos.nome = erro.campos.nome
      errosDosCampos.fotoUrl = erro.campos.fotoUrl
      errosDosCampos.whatsapp = erro.campos.whatsapp
      errosDosCampos.curso = erro.campos.curso
      errosDosCampos.chavePix = erro.campos.chavePix ?? erro.campos.tipoChavePix
      errosDosCampos.consumoKmPorLitro = erro.campos.consumoKmPorLitro
      errosDosCampos.veiculoModelo = erro.campos.veiculoModelo
      errosDosCampos.veiculoCor = erro.campos.veiculoCor
      errosDosCampos.veiculoPlaca = erro.campos.veiculoPlaca
      errosDosCampos.cidadeEstudo = erro.campos.cidadeEstudoId
      await focarPrimeiroErro()
    } else if (erro.codigo === 'CIDADE_NAO_ENCONTRADA') {
      errosDosCampos.cidadeNatal = 'Escolha a sua cidade na lista'
      await focarPrimeiroErro()
    } else {
      await mostrarAviso(erro.message)
    }
  } finally {
    salvando.value = false
  }
}
</script>

<template>
  <div class="min-h-dvh bg-neblina">
    <CabecalhoDaTela titulo="Meu perfil" />

    <main class="mx-auto max-w-md px-4 pt-6 pb-[max(3rem,env(safe-area-inset-bottom))]">
      <p v-if="situacao === 'carregando'" class="py-12 text-center text-apoio" role="status">
        Carregando o seu perfil…
      </p>

      <div v-else-if="situacao === 'falha'" class="grid gap-4 py-8 text-center">
        <p class="text-apoio" role="alert">Não foi possível carregar o seu perfil.</p>
        <BotaoPrincipal type="button" class="w-full" @click="carregar"
          >Tentar de novo</BotaoPrincipal
        >
      </div>

      <form v-else ref="formularioEl" class="grid gap-5" novalidate @submit.prevent="salvar">
        <div class="grid justify-items-center gap-2">
          <img
            v-if="fotoParaMostrar"
            :src="fotoParaMostrar"
            alt="Sua foto"
            class="size-20 rounded-full border-2 border-linha object-cover"
            referrerpolicy="no-referrer"
            @error="fotoQuebrada = true"
          />
          <div
            v-else
            class="flex size-20 items-center justify-center rounded-full border-2 border-linha bg-superficie text-2xl font-extrabold text-placa-texto"
            aria-hidden="true"
          >
            {{ iniciais }}
          </div>
          <p class="text-[0.9375rem] text-apoio">{{ sessao.usuario?.email }}</p>
        </div>

        <AvisoDoFormulario v-if="aviso" ref="caixaDeAviso" :mensagem="aviso" />

        <CampoTexto
          v-model="formulario.nome"
          rotulo="Nome"
          :erro="errosDosCampos.nome"
          name="nome"
          autocomplete="name"
          placeholder="Seu nome"
          :maxlength="NOME_MAXIMO"
          required
        />

        <CampoTexto
          v-model="formulario.fotoUrl"
          rotulo="Foto (opcional)"
          :erro="errosDosCampos.fotoUrl"
          dica="Cole o link de uma foto sua, que comece com https://"
          type="url"
          name="fotoUrl"
          inputmode="url"
          autocapitalize="none"
          spellcheck="false"
          placeholder="https://"
          :maxlength="FOTO_URL_MAXIMO"
        />

        <CampoTexto
          v-model="formulario.whatsapp"
          rotulo="WhatsApp"
          :erro="errosDosCampos.whatsapp"
          type="tel"
          name="whatsapp"
          autocomplete="tel-national"
          inputmode="tel"
          placeholder="(DD) 9XXXX-XXXX"
          maxlength="20"
        />

        <CampoTexto
          v-model="formulario.curso"
          rotulo="Curso"
          :erro="errosDosCampos.curso"
          name="curso"
          placeholder="Ex.: Engenharia Ambiental"
          :maxlength="CURSO_MAXIMO"
        />

        <CampoCidade
          v-model="formulario.cidadeNatal"
          rotulo="Cidade natal"
          placeholder="Sua cidade"
          :erro="errosDosCampos.cidadeNatal"
          name="cidadeNatal"
        />

        <CampoCidade
          v-model="formulario.cidadeEstudo"
          rotulo="Cidade onde você estuda"
          placeholder="Cidade da faculdade"
          :erro="errosDosCampos.cidadeEstudo"
          dica="Com as duas cidades, o início já mostra as caronas da sua rota, nos dois sentidos."
          name="cidadeEstudo"
        />

        <fieldset class="grid gap-4 border-t-2 border-linha pt-5">
          <legend class="float-left mb-1 w-full text-[1.0625rem] font-extrabold">
            Para quem dá carona
          </legend>
          <label class="grid gap-1.5 text-[0.9375rem] font-bold" for="tipo-chave-pix">
            Tipo da chave Pix
            <select
              id="tipo-chave-pix"
              v-model="formulario.tipoChavePix"
              name="tipoChavePix"
              class="min-h-12 w-full rounded-placa border-2 border-linha bg-neblina px-3.5"
            >
              <option value="">Escolha o tipo</option>
              <option v-for="tipo in TIPOS_DE_CHAVE_PIX" :key="tipo.valor" :value="tipo.valor">
                {{ tipo.texto }}
              </option>
            </select>
          </label>
          <CampoTexto
            v-model="formulario.chavePix"
            rotulo="Chave Pix"
            :erro="errosDosCampos.chavePix"
            dica="Necessária para anunciar com divisão de custos."
            name="chavePix"
            :type="formulario.tipoChavePix === 'EMAIL' ? 'email' : 'text'"
            :inputmode="
              formulario.tipoChavePix === 'CPF' || formulario.tipoChavePix === 'CNPJ'
                ? 'numeric'
                : formulario.tipoChavePix === 'TELEFONE'
                  ? 'tel'
                  : formulario.tipoChavePix === 'EMAIL'
                    ? 'email'
                    : 'text'
            "
            :placeholder="tipoDaChave?.exemplo ?? 'Escolha o tipo acima'"
            :disabled="!formulario.tipoChavePix && !formulario.chavePix"
            autocapitalize="none"
            spellcheck="false"
            :maxlength="CHAVE_PIX_MAXIMO"
          />
          <CampoTexto
            v-model="formulario.consumo"
            rotulo="Consumo do carro na estrada (km/l)"
            :erro="errosDosCampos.consumoKmPorLitro"
            dica="Opcional. Ex.: 12,5. Preenche a calculadora do valor justo ao anunciar."
            name="consumo"
            inputmode="decimal"
            autocomplete="off"
            maxlength="4"
          />
          <CampoTexto
            v-model="formulario.veiculoModelo"
            rotulo="Modelo do veículo (opcional)"
            :erro="errosDosCampos.veiculoModelo"
            dica="Salvo como veículo padrão para preencher automaticamente ao anunciar uma carona."
            name="veiculoModelo"
            placeholder="Ex.: Fiat Argo 1.0"
            :maxlength="VEICULO_MODELO_MAXIMO"
          />
          <div class="grid grid-cols-1 gap-4 min-[360px]:grid-cols-2 min-[360px]:gap-3">
            <CampoTexto
              v-model="formulario.veiculoCor"
              rotulo="Cor (opcional)"
              :erro="errosDosCampos.veiculoCor"
              name="veiculoCor"
              placeholder="Ex.: Prata"
              :maxlength="VEICULO_COR_MAXIMO"
            />
            <CampoTexto
              v-model="formulario.veiculoPlaca"
              rotulo="Placa (opcional)"
              :erro="errosDosCampos.veiculoPlaca"
              name="veiculoPlaca"
              placeholder="Ex.: ABC1D23"
              autocapitalize="characters"
              spellcheck="false"
              :maxlength="VEICULO_PLACA_MAXIMO"
            />
          </div>
        </fieldset>

        <p class="text-[0.9375rem] text-apoio">
          Curso e cidade natal aparecem para quem vê as suas viagens. WhatsApp e chave Pix, só para
          quem reservar uma vaga.
        </p>

        <!-- Sempre na página, para o leitor de tela anunciar quando o texto aparece -->
        <p
          role="status"
          :class="
            salvo
              ? 'rounded-placa border-2 border-placa-texto/40 bg-placa-texto/8 px-4 py-3 text-[0.9375rem] font-semibold text-placa-texto'
              : 'sr-only'
          "
        >
          {{ salvo ? 'Perfil salvo.' : '' }}
        </p>

        <BotaoPrincipal
          type="submit"
          class="w-full"
          :carregando="salvando"
          texto-carregando="Salvando"
        >
          Salvar
        </BotaoPrincipal>
      </form>

      <PainelVerificacaoUniversitaria
        v-if="situacao === 'pronto'"
        :selo="perfilAtual?.verificacaoUniversitaria ?? null"
        :curso="formulario.curso"
      />

      <SuaConta v-if="situacao === 'pronto'" />
    </main>
  </div>
</template>
