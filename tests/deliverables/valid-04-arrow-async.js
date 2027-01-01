const load = async (id, retries = 3, ...tags) => {
  let data = await fetchData(id);
  return data;
};
